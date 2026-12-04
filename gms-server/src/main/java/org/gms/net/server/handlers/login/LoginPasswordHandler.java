/*
 This file is part of the OdinMS Maple Story Server
 Copyright (C) 2008 Patrick Huy <patrick.huy@frz.cc>
 Matthias Butz <matze@odinms.de>
 Jan Christian Meyer <vimes@odinms.de>

 This program is free software: you can redistribute it and/or modify
 it under the terms of the GNU Affero General Public License as
 published by the Free Software Foundation version 3 as published by
 the Free Software Foundation. You may not use, modify or distribute
 this program under any other version of the GNU Affero General Public
 License.

 This program is distributed in the hope that it will be useful,
 but WITHOUT ANY WARRANTY; without even the implied warranty of
 MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 GNU Affero General Public License for more details.

 You should have received a copy of the GNU Affero General Public License
 along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package org.gms.net.server.handlers.login;

import org.gms.client.Client;
import org.gms.client.DefaultDates;
import org.gms.config.GameConfig;
import org.gms.net.PacketHandler;
import org.gms.net.packet.InPacket;
import org.gms.net.server.Server;
import org.gms.net.server.coordinator.session.Hwid;
import org.gms.util.BCrypt;
import org.gms.util.DatabaseConnection;
import org.gms.util.HexTool;
import org.gms.util.PacketCreator;

import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.Calendar;

public final class LoginPasswordHandler implements PacketHandler {

    @Override
    public boolean validateState(Client c) {
        return !c.isLoggedIn();
    }

    @Override
    public final void handlePacket(InPacket p, Client c) {
        String remoteHost = c.getRemoteAddress();
        if (remoteHost.contentEquals("null")) {
            c.sendPacket(PacketCreator.getLoginFailed(14));          // thanks Alchemist for noting remoteHost could be null
            return;
        }

        // 某国内极具影响力的天花板私服 客户端的登录包在账号字符串前额外有 4 字节前缀（每次会话不同），
        // 原生 v92 包没有。用首个 u16 是否是合理账号长度来自适应区分。
        int start = p.getPosition();
        short firstLen = p.readShort();
        if (firstLen < 0 || firstLen > 20) {
            p.seek(start + 4);  // 跳过 某国内极具影响力的天花板私服 前缀
            c.setWingsPacketPrefix(true);  // 后续包统一跳过该前缀
        } else {
            p.seek(start);
        }
        String login = p.readString();
        String pwd = p.readString();
        c.setAccountName(login);
        org.slf4j.LoggerFactory.getLogger(LoginPasswordHandler.class).info("DEBUG 登录请求 login=[{}] pwdHex=[{}] len={}", login, HexTool.toHexString(pwd.getBytes(java.nio.charset.StandardCharsets.UTF_8)), pwd.length());

        // v92 登录包尾部结构不同于 v83（不再有 skip(6)+4 字节 hwid 的固定偏移）。
        // 单机本地化环境下用远端地址派生稳定 hwid，供会话/多开协调使用。
        int hostHash = remoteHost.hashCode();
        byte[] hwidNibbles = new byte[]{(byte) (hostHash >>> 24), (byte) (hostHash >>> 16), (byte) (hostHash >>> 8), (byte) hostHash};
        Hwid hwid = new Hwid(HexTool.toCompactHexString(hwidNibbles));
        // 某国内极具影响力的天花板私服 客户端实测会把密码编码成带前导 '/'（如 test -> /test），
        // 登录、自动注册和 bcrypt 迁移统一使用去掉前导 '/' 后的密码。
        String authPwd = pwd;
        if (pwd.startsWith("/") && pwd.length() > 1) {
            authPwd = pwd.substring(1);
            org.slf4j.LoggerFactory.getLogger(LoginPasswordHandler.class).warn(
                    "登录密码带前导 '/'（客户端发送 {}），按 {} 校验 login=[{}]", pwd, authPwd, login);
        }
        int loginok = c.login(login, authPwd, hwid);
        org.slf4j.LoggerFactory.getLogger(LoginPasswordHandler.class).info("DEBUG loginok={}", loginok);

        if (GameConfig.getServerBoolean("automatic_register") && loginok == 5) {
            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("INSERT INTO accounts (name, password, birthday, tempban, tos) VALUES (?, ?, ?, ?, 1);", Statement.RETURN_GENERATED_KEYS)) { //Jayd: Added birthday, tempban; tos=1 避免 v92 客户端卡在服务条款
                ps.setString(1, login);
                ps.setString(2, GameConfig.getServerBoolean("bcrypt_migration") ? BCrypt.hashpw(authPwd, BCrypt.gensalt(12)) : BCrypt.hashpwSHA512(authPwd));
                ps.setDate(3, Date.valueOf(DefaultDates.getBirthday()));
                ps.setTimestamp(4, Timestamp.valueOf(DefaultDates.getTempban()));
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    c.setAccID(rs.getInt(1));
                }
            } catch (SQLException | NoSuchAlgorithmException e) {
                c.setAccID(-1);
                e.printStackTrace();
            } finally {
                loginok = c.login(login, pwd, hwid);
            }
        }

        if (GameConfig.getServerBoolean("bcrypt_migration") && (loginok <= -10)) { // -10 means migration to bcrypt, -23 means TOS wasn't accepted
            try (Connection con = DatabaseConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement("UPDATE accounts SET password = ? WHERE name = ?;")) {
                ps.setString(1, BCrypt.hashpw(authPwd, BCrypt.gensalt(12)));
                ps.setString(2, login);
                ps.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                loginok = (loginok == -10) ? 0 : 23;
            }
        }

        if (c.hasBannedIP() || c.hasBannedMac()) {
            c.sendPacket(PacketCreator.getLoginFailed(3));
            return;
        }
        Calendar tempban = c.getTempBanCalendarFromDB();
        if (tempban != null) {
            if (tempban.getTimeInMillis() > Calendar.getInstance().getTimeInMillis()) {
                c.sendPacket(PacketCreator.getTempBan(tempban.getTimeInMillis(), c.getGReason()));
                return;
            }
        }
        if (loginok == 3) {
            c.sendPacket(PacketCreator.getPermBan(c.getGReason()));//crashes but idc :D
            return;
        } else if (loginok != 0) {
            c.sendLoginFailure(loginok);
            return;
        }
        if (c.finishLogin() == 0) {
            c.checkChar(c.getAccID());
            login(c);
        } else {
            c.sendLoginFailure(7);
        }
    }

    private static void login(Client c) {
        c.sendPacket(PacketCreator.getAuthSuccess(c));//why the fk did I do c.getAccountName()?
        Server.getInstance().registerLoginState(c);
    }
}
