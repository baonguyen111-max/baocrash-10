import os
import re
import sys
import time
import socket
import subprocess
import tempfile
import threading
from flask import Flask, request, jsonify, Response, render_template_string
from werkzeug.exceptions import RequestEntityTooLarge

app = Flask(__name__)
app.config["MAX_CONTENT_LENGTH"] = 1024 * 1024 * 1024  # Tăng lên 1GB
HOST = "127.0.0.1"
PORT = 5000
_SCREEN_SIZE_CACHE = {}

GLOBAL_LOCKDOWN = False
SPAM_PROCESSES = []

PAGE = r"""
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
    <title>ADB Cyber Controller</title>
    <link href="https://fonts.googleapis.com/css2?family=Fira+Code:wght@400;700&display=swap" rel="stylesheet">
    <style>
        :root { 
            --bg: #03070a; 
            --card: rgba(10, 20, 30, 0.85); 
            --neon: #00ffcc; 
            --purple: #b026ff; 
            --text: #e0f7fa; 
            --red: #ff3333; 
            --orange: #ff9900; 
        }
        * { box-sizing: border-box; }
        
        body { 
            font-family: 'Fira Code', monospace; 
            background-color: var(--bg); 
            color: var(--text); 
            margin: 0; 
            padding: 15px; 
            padding-bottom: 50px; 
            overflow-x: hidden;
        }

        /* Background Grid Animation */
        body::before {
            content: '';
            position: fixed;
            top: 0; left: 0; width: 100vw; height: 100vh;
            background-image: 
                linear-gradient(rgba(0, 255, 204, 0.05) 1px, transparent 1px),
                linear-gradient(90deg, rgba(0, 255, 204, 0.05) 1px, transparent 1px);
            background-size: 30px 30px;
            z-index: -1;
            animation: gridMove 10s linear infinite;
        }
        @keyframes gridMove { 0% { background-position: 0 0; } 100% { background-position: 30px 30px; } }

        h1 { 
            text-align: center; 
            color: var(--neon); 
            text-shadow: 0 0 10px var(--neon), 0 0 20px var(--neon), 0 0 40px var(--neon); 
            font-size: 26px; 
            text-transform: uppercase; 
            letter-spacing: 2px; 
            animation: flicker 3s infinite alternate;
        }
        @keyframes flicker { 0%, 19%, 21%, 23%, 25%, 54%, 56%, 100% { opacity: 1; text-shadow: 0 0 10px var(--neon), 0 0 20px var(--neon); } 20%, 24%, 55% { opacity: 0.5; text-shadow: none; } }

        /* LOCKDOWN BUTTON */
        #btn-lockdown { 
            display: flex; justify-content: center; align-items: center; gap: 10px; 
            font-size: 18px; padding: 15px; margin-bottom: 20px; 
            transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275); 
            border-radius: 10px;
            border: 2px solid var(--neon);
            background: rgba(0, 255, 204, 0.1);
            color: var(--neon);
            text-shadow: 0 0 10px var(--neon);
            box-shadow: 0 0 15px rgba(0, 255, 204, 0.3), inset 0 0 15px rgba(0, 255, 204, 0.2);
            cursor: pointer; font-weight: bold; font-family: 'Fira Code', monospace; width: 100%;
        }
        
        .padlock { position: relative; width: 20px; height: 16px; background: var(--neon); border-radius: 3px; transition: 0.3s; box-shadow: 0 0 10px var(--neon); }
        .padlock::before { content: ''; position: absolute; top: -10px; left: 50%; transform: translateX(-50%); width: 12px; height: 12px; border: 2px solid var(--neon); border-bottom: none; border-radius: 6px 6px 0 0; transition: 0.3s; box-shadow: 0 0 5px var(--neon); }
        .btn-unlocked .padlock::before { transform: translateX(-50%) translateY(-5px) rotate(15deg); border-bottom: 2px solid var(--neon); }
        
        .btn-locked { 
            background: rgba(255, 51, 51, 0.15) !important; 
            border-color: var(--red) !important; 
            color: var(--red) !important; 
            box-shadow: 0 0 20px rgba(255,51,51,0.5), inset 0 0 20px rgba(255,51,51,0.3) !important; 
            animation: pulseRed 1s infinite alternate; 
        }
        .btn-locked .padlock { background: var(--red); box-shadow: 0 0 10px var(--red); }
        .btn-locked .padlock::before { border-color: var(--red); transform: translateX(-50%); box-shadow: 0 0 5px var(--red); }
        @keyframes pulseRed { from { box-shadow: 0 0 10px var(--red); } to { box-shadow: 0 0 30px var(--red), 0 0 50px var(--red); } }

        /* CARDS */
        .card { 
            background: var(--card); 
            border: 1px solid rgba(0, 255, 204, 0.3); 
            border-radius: 12px; 
            padding: 15px; 
            margin-bottom: 20px; 
            box-shadow: 0 5px 20px rgba(0,0,0,0.7), inset 0 0 10px rgba(0,255,204,0.05); 
            transition: all 0.3s ease; 
            backdrop-filter: blur(5px);
        }
        .card:hover { 
            transform: translateY(-2px);
            border-color: var(--neon);
            box-shadow: 0 8px 25px rgba(0,255,204,0.2), inset 0 0 20px rgba(0,255,204,0.1); 
        }
        
        .card.neon { border-left: 4px solid var(--neon); }
        .card.neon-purple { border-left: 4px solid var(--purple); box-shadow: 0 5px 20px rgba(0,0,0,0.7), inset 0 0 10px rgba(176,38,255,0.05); }
        .card.neon-purple:hover { border-color: var(--purple); box-shadow: 0 8px 25px rgba(176,38,255,0.2), inset 0 0 20px rgba(176,38,255,0.1); }
        .card.danger { border-left: 4px solid var(--red); box-shadow: 0 5px 20px rgba(0,0,0,0.7), inset 0 0 10px rgba(255,51,51,0.05); }
        .card.danger:hover { border-color: var(--red); box-shadow: 0 8px 25px rgba(255,51,51,0.2), inset 0 0 20px rgba(255,51,51,0.1); }

        .card h3 { margin-top: 0; color: var(--neon); font-size: 16px; border-bottom: 1px solid rgba(0,255,204,0.2); padding-bottom: 8px; letter-spacing: 1px; text-shadow: 0 0 5px rgba(0,255,204,0.5); }
        .card.neon-purple h3 { color: var(--purple); border-bottom-color: rgba(176,38,255,0.2); text-shadow: 0 0 5px rgba(176,38,255,0.5); }
        .card.danger h3 { color: var(--red); border-bottom-color: rgba(255,51,51,0.2); text-shadow: 0 0 5px rgba(255,51,51,0.5); }

        /* INPUTS */
        input, select, textarea { 
            width: 100%; 
            background: rgba(0, 0, 0, 0.6); 
            border: 1px solid rgba(0, 255, 204, 0.4); 
            color: var(--neon); 
            padding: 12px; 
            border-radius: 6px; 
            margin-bottom: 12px; 
            font-family: 'Fira Code', monospace; 
            font-size: 14px; 
            transition: all 0.3s ease; 
            box-shadow: inset 0 0 5px rgba(0,0,0,0.8);
        }
        input:focus, select:focus, textarea:focus { 
            outline: none; 
            border-color: var(--neon); 
            box-shadow: 0 0 15px rgba(0,255,204,0.3), inset 0 0 5px rgba(0,255,204,0.2); 
            background: rgba(0, 255, 204, 0.05);
        }

        /* BUTTONS */
        button:not(#btn-lockdown) { 
            width: 100%; 
            padding: 12px; 
            background: rgba(0, 255, 204, 0.05); 
            color: var(--neon); 
            border: 1px solid var(--neon); 
            border-radius: 6px; 
            font-weight: bold; 
            cursor: pointer; 
            transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1); 
            font-size: 14px; 
            margin-bottom: 8px; 
            position: relative; 
            overflow: hidden; 
            font-family: 'Fira Code', monospace;
            text-transform: uppercase;
            letter-spacing: 1px;
        }
        button:not(#btn-lockdown)::before { 
            content: ''; position: absolute; top: 50%; left: 50%; width: 300%; height: 300%; 
            background: radial-gradient(circle, rgba(0,255,204,0.4) 0%, transparent 60%); 
            transform: translate(-50%, -50%) scale(0); opacity: 0; transition: transform 0.4s, opacity 0.4s; 
        }
        button:not(#btn-lockdown):hover::before { transform: translate(-50%, -50%) scale(1); opacity: 1; }
        button:not(#btn-lockdown):hover { background: rgba(0, 255, 204, 0.15); box-shadow: 0 0 15px rgba(0,255,204,0.4); }
        button:not(#btn-lockdown):active { transform: scale(0.95); background: var(--neon); color: var(--bg); box-shadow: 0 0 30px var(--neon); }
        
        button:disabled { opacity: 0.3; cursor: not-allowed; transform: none; filter: grayscale(100%); box-shadow: none; }
        
        .btn-purple { color: var(--purple); border-color: var(--purple); background: rgba(176, 38, 255, 0.05); }
        .btn-purple::before { background: radial-gradient(circle, rgba(176,38,255,0.4) 0%, transparent 60%); }
        .btn-purple:hover { background: rgba(176, 38, 255, 0.15); box-shadow: 0 0 15px rgba(176,38,255,0.4); }
        .btn-purple:active { background: var(--purple); color: white; box-shadow: 0 0 30px var(--purple); }
        
        .btn-red { color: var(--red); border-color: var(--red); background: rgba(255, 51, 51, 0.05); }
        .btn-red::before { background: radial-gradient(circle, rgba(255,51,51,0.4) 0%, transparent 60%); }
        .btn-red:hover { background: rgba(255, 51, 51, 0.15); box-shadow: 0 0 15px rgba(255,51,51,0.4); }
        .btn-red:active { background: var(--red); color: white; box-shadow: 0 0 30px var(--red); }
        
        .btn-orange { color: var(--orange); border-color: var(--orange); background: rgba(255, 153, 0, 0.05); }
        .btn-orange::before { background: radial-gradient(circle, rgba(255,153,0,0.4) 0%, transparent 60%); }
        .btn-orange:hover { background: rgba(255, 153, 0, 0.15); box-shadow: 0 0 15px rgba(255,153,0,0.4); }
        .btn-orange:active { background: var(--orange); color: black; box-shadow: 0 0 30px var(--orange); }

        .row { display: flex; gap: 10px; }
        .col { flex: 1; }
        .grid-btns { display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 8px; }

        /* OUTPUT CONSOLE */
        #output { 
            background: #000; 
            color: var(--neon); 
            padding: 15px; 
            border-radius: 6px; 
            font-family: 'Fira Code', monospace; 
            font-size: 13px; 
            white-space: pre-wrap; 
            word-wrap: break-word; 
            max-height: 300px; 
            overflow-y: auto; 
            border: 1px solid rgba(0,255,204,0.3); 
            margin-top: 15px; 
            box-shadow: inset 0 0 15px rgba(0,255,204,0.15), 0 0 10px rgba(0,0,0,0.8); 
            text-shadow: 0 0 5px rgba(0,255,204,0.5);
        }
        #output::-webkit-scrollbar { width: 8px; }
        #output::-webkit-scrollbar-track { background: #000; }
        #output::-webkit-scrollbar-thumb { background: var(--neon); border-radius: 4px; }

        .progress-container { background: #000; border-radius: 10px; height: 12px; overflow: hidden; margin-bottom: 10px; display: none; border: 1px solid rgba(0,255,204,0.3); box-shadow: inset 0 0 10px rgba(0,0,0,0.8); }
        .progress-bar { background: linear-gradient(90deg, var(--purple), var(--neon)); height: 100%; width: 0%; transition: width 0.2s; box-shadow: 0 0 15px var(--neon); }
        
        .screen-container { position: relative; display: inline-block; width: 100%; margin-top: 10px; touch-action: none; }
        #screen-view { width: 100%; border-radius: 8px; border: 2px solid rgba(0,255,204,0.5); display: none; background: #000; user-select: none; box-shadow: 0 0 20px rgba(0,255,204,0.2); }
        
        .loading-spinner { display: inline-block; width: 14px; height: 14px; border: 2px solid rgba(0,255,204,0.2); border-radius: 50%; border-top-color: var(--neon); animation: spin 0.8s linear infinite; margin-right: 8px; vertical-align: middle; }
        @keyframes spin { to { transform: rotate(360deg); } }
        
        /* BUTTON EFFECTS */
        button.btn-sending { color: var(--purple) !important; border-color: var(--purple) !important; box-shadow: 0 0 15px rgba(176,38,255,0.4) !important; }
        button.btn-sending::after { content: ''; position: absolute; bottom: 0; left: 0; height: 3px; background: var(--purple); width: 0%; animation: progressLine 1.2s ease-in-out forwards; box-shadow: 0 0 10px var(--purple); }
        @keyframes progressLine { 0% { width: 0%; } 100% { width: 100%; } }
        
        button.btn-sent { background: rgba(0, 255, 204, 0.2) !important; border-color: var(--neon) !important; color: var(--neon) !important; box-shadow: 0 0 25px rgba(0,255,204,0.6), inset 0 0 15px rgba(0,255,204,0.4) !important; animation: pulse 0.4s ease-out; }
        @keyframes pulse { 0% { transform: scale(1); } 50% { transform: scale(1.05); } 100% { transform: scale(1); } }
        
        .spam-timer { display: none; text-align: center; font-size: 24px; color: var(--red); font-weight: bold; margin-top: 15px; text-shadow: 0 0 15px var(--red), 0 0 30px var(--red); animation: blink 0.5s infinite alternate; font-family: 'Fira Code', monospace; letter-spacing: 2px; }
        @keyframes blink { from { opacity: 1; transform: scale(1.05); } to { opacity: 0.5; transform: scale(1); } }
    </style>
</head>
<body>
    <h1>ADB Web Controller</h1>

    <button id="btn-lockdown" class="btn-unlocked" onclick="toggleLockdown()">
        <div class="padlock"></div> KHÓA KHẨN CẤP
    </button>

    <div id="main-ui">
        <div class="card neon">
            <h3>Thiết bị</h3>
            <select id="device-select"></select>
            <button onclick="runBtn(this, refreshDevices)">Làm mới thiết bị</button>
        </div>

        <div class="card neon-purple">
            <h3>Pair / Connect</h3>
            <input type="text" id="pair-host" placeholder="IP (192.168...)">
            <div class="row">
                <div class="col"><input type="text" id="pair-port" placeholder="Pair Port"></div>
                <div class="col"><input type="text" id="pair-code" placeholder="Mã ghép đôi"></div>
            </div>
            <button class="btn-purple" onclick="runBtn(this, pairDevice)">ADB Pair</button>
            <hr style="border-color: rgba(176,38,255,0.3); margin: 15px 0;">
            <input type="text" id="connect-port" placeholder="Connect Port (5555)" value="5555">
            <button class="btn-purple" onclick="runBtn(this, connectDevice)">ADB Connect</button>
        </div>

        <div class="card neon">
            <h3>Xem & Điều khiển màn hình</h3>
            <button onclick="toggleScreen()" id="btn-screen">Bật Xem Màn Hình</button>
            <div class="screen-container">
                <img id="screen-view" src="" alt="Screen">
            </div>
            <button onclick="runBtn(this, screenshot)" style="margin-top:10px;">Chụp Màn Hình</button>
        </div>

        <div class="card">
            <h3>Gửi chữ lên giữa màn hình</h3>
            <input type="text" id="notif-text" placeholder="Nhập chữ cần hiện...">
            <button onclick="runBtn(this, sendNotification)">Gửi thông báo</button>
        </div>

        <div class="card">
            <h3>Điều hướng & Âm lượng</h3>
            <div class="grid-btns">
                <button onclick="btnAction(this, 'home')">Home</button>
                <button onclick="btnAction(this, 'back')">Back</button>
                <button onclick="btnAction(this, 'recent')">Gần đây</button>
                <button onclick="btnAction(this, 'vol_down')">Giảm Vol</button>
                <button onclick="btnAction(this, 'mute')">Tắt tiếng</button>
                <button onclick="btnAction(this, 'vol_up')">Tăng Vol</button>
                <button onclick="btnAction(this, 'wake')">Đánh thức</button>
                <button onclick="btnAction(this, 'sleep')">Tắt MH</button>
                <button onclick="btnAction(this, 'reboot')" class="btn-red" style="grid-column: span 3;">Khởi động lại</button>
            </div>
        </div>

        <div class="card">
            <h3>Gửi Text (Ô nhập)</h3>
            <textarea id="text-input" rows="2" placeholder="Nhập text..."></textarea>
            <div class="row">
                <button class="col" onclick="runBtn(this, () => sendText(false))">Gửi</button>
                <button class="col" onclick="runBtn(this, () => sendText(true))">Gửi + Enter</button>
            </div>
        </div>

        <div class="card neon-purple">
            <h3>Nhập Mật Khẩu</h3>
            <input type="password" id="pass-input" placeholder="Nhập pass...">
            <div class="row">
                <button class="btn-purple col" onclick="runBtn(this, () => sendPass(false))">Gửi</button>
                <button class="btn-purple col" onclick="runBtn(this, () => sendPass(true))">Gửi + Enter</button>
            </div>
        </div>

        <div class="card">
            <h3>Lướt Video</h3>
            <div class="grid-btns">
                <button onclick="runBtn(this, () => swipeVideo('next'))">Video Tiếp</button>
                <button onclick="runBtn(this, () => swipeVideo('prev'))">Video Trước</button>
                <button onclick="runBtn(this, openTikTok)">Mở TikTok</button>
                <button onclick="runBtn(this, openYouTube)">Mở YouTube</button>
            </div>
        </div>

        <div class="card">
            <h3>Ứng dụng</h3>
            <input type="text" id="app-name-input" placeholder="Nhập tên App (VD: facebook, zalo)">
            <button onclick="runBtn(this, searchAndOpenApp)">Tìm & Mở App</button>
            <hr style="border-color: rgba(0,255,204,0.2); margin: 10px 0;">
            <input type="text" id="pkg-input" placeholder="Hoặc nhập chính xác Package (com.facebook.katana)">
            <div class="grid-btns" style="grid-template-columns: 1fr 1fr;">
                <button onclick="runBtn(this, openPackage)">Mở Package</button>
                <button onclick="runBtn(this, uninstallApp)" class="btn-red">Gỡ App</button>
            </div>
        </div>

        <div class="card">
            <h3>Cài đặt APK</h3>
            <input type="file" id="apk-file" accept=".apk">
            <div class="progress-container" id="prog-container">
                <div class="progress-bar" id="prog-bar"></div>
            </div>
            <div id="prog-text" style="text-align:center; font-size:12px; margin-bottom:10px; color:var(--neon);"></div>
            <button onclick="uploadApk(this)" id="btn-upload">Cài file APK</button>
        </div>

        <div class="card">
            <h3>Thông tin thiết bị</h3>
            <button onclick="runBtn(this, getInfo)">Kiểm tra Pin & Thiết bị</button>
        </div>

        <div class="card danger">
            <h3>Lag / Spam (Tự dừng 10s)</h3>
            <div class="row">
                <div class="col">
                    <select id="lag-mode">
                        <option value="ghost_touch">Spam Cảm ứng (Đơ MH)</option>
                        <option value="app">Spam Mở App</option>
                        <option value="screen">Bật/Tắt Màn hình</option>
                        <option value="flood">Spam Tổ hợp</option>
                    </select>
                </div>
                <div class="col">
                    <input type="number" id="lag-time" value="10" min="1" max="10">
                </div>
            </div>
            <button onclick="runBtn(this, triggerLag)" class="btn-red">Bắt đầu Lag</button>
            <div class="spam-timer" id="spam-timer">PHÁ: <span id="timer-count">10</span>s</div>
        </div>

        <div class="card danger">
            <h3>PHÁ MÁY (Siêu khó chịu)</h3>
            <div class="grid-btns" style="grid-template-columns: 1fr 1fr;">
                <button onclick="btnDestroy(this, 'volume_max')" class="btn-orange">Max Âm Lượng</button>
                <button onclick="btnDestroy(this, 'brightness_max')" class="btn-orange">Max Sáng MH</button>
                <button onclick="btnDestroy(this, 'brightness_min')" class="btn-orange">Min Sáng MH</button>
                <button onclick="btnDestroy(this, 'vibrate')" class="btn-orange">Rung Liên Tục</button>
                <button onclick="btnDestroy(this, 'hell')" class="btn-orange" style="grid-column: span 2;">🔥 KÍCH HOẠT ĐỊA NGỤC 🔥</button>
            </div>
        </div>
    </div>

    <pre id="output">Sẵn sàng.</pre>

    <script>
        let allDevices = [];
        let realWidth = 0, realHeight = 0;
        let touchStartX = 0, touchStartY = 0;
        let screenInterval = null;
        let spamTimerInterval = null;
        let isLocked = false;

        function show(val) {
            const out = document.getElementById('output');
            if (typeof val === 'object') out.textContent = JSON.stringify(val, null, 2);
            else out.textContent = val;
            out.scrollTop = out.scrollHeight;
        }

        function getSerial() {
            const sel = document.getElementById('device-select');
            if (!sel.value) { show('Lỗi: Chưa chọn thiết bị'); return null; }
            return sel.value;
        }

        async function api(url, data = {}, method = 'POST') {
            try {
                const options = { method, headers: { 'Content-Type': 'application/json' } };
                if (method === 'POST') {
                    if (!data.serial) data.serial = getSerial();
                    if (!data.serial && url !== '/api/pair' && url !== '/api/connect' && url !== '/api/lockdown') return;
                    options.body = JSON.stringify(data);
                }
                const res = await fetch(url, options);
                const text = await res.text();
                let json;
                try { json = JSON.parse(text); } catch(e) { json = { result: text }; }
                if (json.error) throw new Error(json.error);
                show(json.result || json);
                return json;
            } catch (e) {
                show('Lỗi: ' + e.message);
                throw e;
            }
        }

        async function toggleLockdown() {
            const btn = document.getElementById('btn-lockdown');
            isLocked = !isLocked;
            
            await api('/api/lockdown', { state: isLocked });
            
            if (isLocked) {
                btn.className = 'btn-locked';
                btn.innerHTML = '<div class="padlock"></div> ĐANG KHÓA KHẨN CẤP';
                if (screenInterval) { clearInterval(screenInterval); screenInterval = null; }
                document.getElementById('screen-view').src = '';
                document.getElementById('screen-view').style.display = 'none';
            } else {
                btn.className = 'btn-unlocked';
                btn.innerHTML = '<div class="padlock"></div> KHÓA KHẨN CẤP';
            }
            
            const allBtns = document.querySelectorAll('#main-ui button');
            allBtns.forEach(b => b.disabled = isLocked);
            const inputs = document.querySelectorAll('#main-ui input, #main-ui select, #main-ui textarea');
            inputs.forEach(i => i.disabled = isLocked);
        }

        async function runBtn(btn, task) {
            if (btn.disabled || isLocked) return;
            const orig = btn.innerHTML;
            btn.disabled = true;
            btn.classList.add('btn-sending');
            btn.classList.remove('btn-sent');
            btn.innerHTML = '<span class="loading-spinner"></span> GỬI...';
            try {
                await task();
                btn.innerHTML = 'THÀNH CÔNG ✓';
                btn.classList.add('btn-sent');
                btn.classList.remove('btn-sending');
            } catch (e) {
                btn.innerHTML = 'THỬ LẠI';
                btn.classList.remove('btn-sending');
            } finally {
                setTimeout(() => {
                    btn.disabled = isLocked;
                    btn.innerHTML = orig;
                    btn.classList.remove('btn-sent', 'btn-sending');
                }, 1300);
            }
        }

        async function refreshDevices() {
            try {
                const res = await fetch('/api/devices');
                const data = await res.json();
                const sel = document.getElementById('device-select');
                const oldVal = sel.value;
                sel.innerHTML = '<option value="">-- Chọn thiết bị --</option>';
                allDevices = data.devices || [];
                allDevices.forEach(d => {
                    const opt = document.createElement('option');
                    opt.value = d.serial;
                    opt.textContent = d.serial + ' (' + d.state + ')';
                    sel.appendChild(opt);
                });
                if (allDevices.find(d => d.serial === oldVal)) sel.value = oldVal;
                else if (allDevices.length === 1) sel.value = allDevices[0].serial;
            } catch(e) { show('Lỗi tải thiết bị'); }
        }

        function pairDevice() {
            const host = document.getElementById('pair-host').value;
            const port = document.getElementById('pair-port').value;
            const code = document.getElementById('pair-code').value;
            if (!host || !port || !code) throw new Error('Nhập đủ IP, Port, Mã Pair');
            return api('/api/pair', { host, port, code }).then(() => refreshDevices());
        }

        function connectDevice() {
            const host = document.getElementById('pair-host').value;
            const port = document.getElementById('connect-port').value;
            if (!host || !port) throw new Error('Nhập đủ IP và Port Connect');
            return api('/api/connect', { host, port }).then(() => refreshDevices());
        }

        async function updateDeviceSize() {
            const serial = getSerial();
            if (!serial) return;
            try {
                const res = await fetch('/api/action', { method: 'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify({serial, action: 'get_size'})});
                const data = await res.json();
                if (data.width && data.height) { realWidth = data.width; realHeight = data.height; }
            } catch(e) {}
        }

        function toggleScreen() {
            if (isLocked) return;
            const img = document.getElementById('screen-view');
            const btn = document.getElementById('btn-screen');
            if (screenInterval) {
                clearInterval(screenInterval); screenInterval = null;
                img.style.display = 'none'; img.src = ''; btn.textContent = 'Bật Xem Màn Hình';
            } else {
                img.style.display = 'block'; btn.textContent = 'Tắt Xem Màn Hình';
                const serial = getSerial();
                if (!serial) return;
                updateDeviceSize();
                img.src = '/api/stream?serial=' + serial;
            }
        }

        function screenshot() {
            const serial = getSerial();
            if (!serial) throw new Error('Chưa chọn thiết bị');
            const a = document.createElement('a');
            a.href = '/api/screen?serial=' + serial;
            a.download = 'screenshot_' + Date.now() + '.png';
            a.click();
        }

        const screenImg = document.getElementById('screen-view');
        screenImg.addEventListener('touchstart', (e) => {
            if (isLocked) return;
            e.preventDefault();
            const rect = screenImg.getBoundingClientRect();
            const touch = e.touches[0];
            touchStartX = (touch.clientX - rect.left) / rect.width;
            touchStartY = (touch.clientY - rect.top) / rect.height;
        }, { passive: false });

        screenImg.addEventListener('touchend', (e) => {
            if (isLocked) return;
            e.preventDefault();
            const rect = screenImg.getBoundingClientRect();
            const touch = e.changedTouches[0];
            const endX = (touch.clientX - rect.left) / rect.width;
            const endY = (touch.clientY - rect.top) / rect.height;
            const rx = Math.round(touchStartX * realWidth);
            const ry = Math.round(touchStartY * realHeight);
            const rx2 = Math.round(endX * realWidth);
            const ry2 = Math.round(endY * realHeight);
            const dist = Math.hypot(endX - touchStartX, endY - touchStartY);
            if (dist < 0.05) api('/api/touch', { action: 'tap', x: rx, y: ry });
            else api('/api/touch', { action: 'swipe', x: rx, y: ry, x2: rx2, y2: ry2, duration: 150 });
        }, { passive: false });

        screenImg.addEventListener('mousedown', (e) => {
            if (isLocked) return;
            const rect = screenImg.getBoundingClientRect();
            touchStartX = (e.clientX - rect.left) / rect.width;
            touchStartY = (e.clientY - rect.top) / rect.height;
        });

        screenImg.addEventListener('mouseup', (e) => {
            if (isLocked) return;
            const rect = screenImg.getBoundingClientRect();
            const endX = (e.clientX - rect.left) / rect.width;
            const endY = (e.clientY - rect.top) / rect.height;
            const rx = Math.round(touchStartX * realWidth);
            const ry = Math.round(touchStartY * realHeight);
            const dist = Math.hypot(endX - touchStartX, endY - touchStartY);
            if (dist < 0.05) api('/api/touch', { action: 'tap', x: rx, y: ry });
            else api('/api/touch', { action: 'swipe', x: rx, y: ry, x2: Math.round(endX * realWidth), y2: Math.round(endY * realHeight), duration: 150 });
        });

        function btnAction(btn, action) {
            runBtn(btn, () => api('/api/action', { action }));
        }

        function btnDestroy(btn, action) {
            runBtn(btn, () => api('/api/destroy', { action }));
        }

        function sendText(isEnter) {
            const text = document.getElementById('text-input').value;
            if (!text) throw new Error('Chưa nhập text');
            return api('/api/text', { text }).then(() => { if (isEnter) return api('/api/action', { action: 'enter' }); });
        }

        function sendPass(isEnter) {
            const pass = document.getElementById('pass-input').value;
            if (!pass) throw new Error('Chưa nhập pass');
            return api('/api/text', { text: pass }).then(() => {
                if (isEnter) return api('/api/action', { action: 'enter' });
            }).then(() => { document.getElementById('pass-input').value = ''; });
        }

        function sendNotification() {
            const text = document.getElementById('notif-text').value;
            if (!text) throw new Error('Chưa nhập chữ');
            return api('/api/notify', { text });
        }

        function openTikTok() { return api('/api/app/open', { package: 'com.zhiliaoapp.musically' }).catch(() => api('/api/app/open', { package: 'com.ss.android.ugc.trill' })); }
        function openYouTube() { return api('/api/app/open', { package: 'com.google.android.youtube' }); }
        
        function swipeVideo(dir) {
            const action = dir === 'next' ? 'swipe_up' : 'swipe_down';
            return api('/api/action', { action });
        }

        function searchAndOpenApp() {
            const appName = document.getElementById('app-name-input').value;
            if (!appName) throw new Error('Nhập tên app');
            return api('/api/app/open_by_name', { app_name: appName });
        }

        function openPackage() {
            const pkg = document.getElementById('pkg-input').value;
            if (!pkg) throw new Error('Chưa nhập package');
            return api('/api/app/open', { package: pkg });
        }

        function uninstallApp() {
            const pkg = document.getElementById('pkg-input').value;
            if (!pkg) throw new Error('Chưa nhập package');
            if (!confirm('Chắc chắn gỡ ' + pkg + '?')) return Promise.resolve();
            return api('/api/app/uninstall', { package: pkg });
        }

        function triggerLag() {
            const mode = document.getElementById('lag-mode').value;
            const time = parseInt(document.getElementById('lag-time').value);
            if (time > 10) throw new Error("Tối đa 10 giây thôi chef!");
            if (!confirm(`Cảnh báo: Làm máy B lag trong ${time} giây?`)) return Promise.resolve();
            
            const timer = document.getElementById('spam-timer');
            const counter = document.getElementById('timer-count');
            timer.style.display = 'block';
            let remain = time;
            counter.textContent = remain;
            
            if (spamTimerInterval) clearInterval(spamTimerInterval);
            spamTimerInterval = setInterval(() => {
                remain--;
                counter.textContent = remain;
                if (remain <= 0) {
                    clearInterval(spamTimerInterval);
                    timer.style.display = 'none';
                }
            }, 1000);
            
            return api('/api/lag', { mode: mode, duration: time });
        }

        function uploadApk(btn) {
            const file = document.getElementById('apk-file').files[0];
            const serial = getSerial();
            if (!file) return show('Chưa chọn file');
            if (!serial) return;
            
            // Kiểm tra dung lượng file (Giới hạn 1GB)
            if (file.size > 1024 * 1024 * 1024) {
                return show('Lỗi: File APK quá lớn (Giới hạn 1GB)');
            }

            const form = new FormData();
            form.append('serial', serial);
            form.append('apk', file);
            
            const xhr = new XMLHttpRequest();
            const prog = document.getElementById('prog-container');
            const bar = document.getElementById('prog-bar');
            const txt = document.getElementById('prog-text');
            
            prog.style.display = 'block';
            btn.disabled = true;
            const orig = btn.innerHTML;
            btn.innerHTML = '<span class="loading-spinner"></span> Đang tải...';
            
            xhr.upload.onprogress = (e) => {
                if (e.lengthComputable) {
                    const pct = Math.round((e.loaded / e.total) * 100);
                    bar.style.width = pct + '%';
                    txt.textContent = `Đang tải lên: ${pct}%`;
                }
            };
            
            xhr.onload = () => {
                btn.disabled = isLocked;
                btn.innerHTML = orig;
                if (xhr.status === 200) {
                    txt.textContent = 'Cài đặt thành công!';
                    bar.style.width = '100%';
                    show(xhr.responseText);
                } else {
                    txt.textContent = 'Lỗi cài đặt!';
                    show(xhr.responseText);
                }
            };
            
            xhr.onerror = () => { btn.disabled = isLocked; btn.innerHTML = orig; txt.textContent = 'Lỗi kết nối!'; };
            xhr.open('POST', '/api/install');
            xhr.send(form);
        }

        function getInfo() { return api('/api/info'); }

        window.onload = refreshDevices;
    </script>
</body>
</html>
"""

def run_adb(serial, *args, timeout=8):
    global GLOBAL_LOCKDOWN
    if GLOBAL_LOCKDOWN:
        raise ValueError("HỆ THỐNG ĐANG BỊ KHÓA KHẨN CẤP!")
    cmd = ["adb"]
    if serial: cmd.extend(["-s", str(serial)])
    cmd.extend([str(a) for a in args])
    try:
        res = subprocess.run(cmd, capture_output=True, text=True, errors="replace", timeout=timeout)
        if res.returncode != 0: raise ValueError(f"ADB Error: {res.stderr.strip() or res.stdout.strip()}")
        return res.stdout.strip()
    except subprocess.TimeoutExpired: raise ValueError("Timeout chờ ADB phản hồi.")
    except FileNotFoundError: raise ValueError("Không tìm thấy chương trình 'adb'.")

def run_adb_bg(serial, *args):
    global GLOBAL_LOCKDOWN, SPAM_PROCESSES
    if GLOBAL_LOCKDOWN: return
    cmd = ["adb"]
    if serial: cmd.extend(["-s", str(serial)])
    cmd.extend([str(a) for a in args])
    try: 
        p = subprocess.Popen(cmd, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        SPAM_PROCESSES.append(p)
    except: pass

def get_serial(data):
    serial = data.get("serial")
    if not serial or not re.match(r"^[a-zA-Z0-9\.\:\-\_]+$", serial): raise ValueError("Serial không hợp lệ.")
    return serial

def device_size(serial):
    if serial in _SCREEN_SIZE_CACHE: return _SCREEN_SIZE_CACHE[serial]
    out = run_adb(serial, "shell", "wm", "size")
    m = re.search(r"(\d+)x(\d+)", out)
    if not m: raise ValueError("Không lấy được kích thước màn hình.")
    w, h = int(m.group(1)), int(m.group(2))
    _SCREEN_SIZE_CACHE[serial] = (w, h)
    return w, h

@app.route("/")
def index(): return render_template_string(PAGE)

@app.route("/api/lockdown", methods=["POST"])
def api_lockdown():
    global GLOBAL_LOCKDOWN, SPAM_PROCESSES
    data = request.json or {}
    state = data.get("state", False)
    GLOBAL_LOCKDOWN = state
    
    if state:
        for p in SPAM_PROCESSES:
            try: p.terminate()
            except: pass
        SPAM_PROCESSES.clear()
        return jsonify({"result": "🔒 ĐÃ KÍCH HOẠT LOCKDOWN. TOÀN BỘ MODULE ĐÃ DỪNG."})
    else:
        return jsonify({"result": "🔓 ĐÃ MỞ KHÓA HỆ THỐNG."})

@app.route("/api/devices")
def api_devices():
    out = run_adb(None, "devices")
    devices = []
    for line in out.splitlines()[1:]:
        parts = line.split()
        if len(parts) >= 2: devices.append({"serial": parts[0], "state": parts[1]})
    return jsonify({"devices": devices})

@app.route("/api/pair", methods=["POST"])
def api_pair():
    data = request.json or {}
    host = data.get("host", ""); port = str(data.get("port", "")); code = str(data.get("code", ""))
    if not re.match(r"^[a-zA-Z0-9\.\-]+$", host): raise ValueError("Host không hợp lệ.")
    if not port.isdigit() or not (1 <= int(port) <= 65535): raise ValueError("Port không hợp lệ.")
    if not code.isdigit(): raise ValueError("Mã Pair không hợp lệ.")
    out = run_adb(None, "pair", f"{host}:{port}", code, timeout=20)
    return jsonify({"result": out})

@app.route("/api/connect", methods=["POST"])
def api_connect():
    data = request.json or {}
    host = data.get("host", ""); port = str(data.get("port", "5555"))
    if not re.match(r"^[a-zA-Z0-9\.\-]+$", host): raise ValueError("Host không hợp lệ.")
    if not port.isdigit() or not (1 <= int(port) <= 65535): raise ValueError("Port không hợp lệ.")
    out = run_adb(None, "connect", f"{host}:{port}", timeout=10)
    return jsonify({"result": out})

@app.route("/api/stream")
def api_stream():
    serial = request.args.get("serial")
    if not serial: return "Missing serial", 400
    def generate():
        while not GLOBAL_LOCKDOWN:
            try:
                cmd = ["adb", "-s", serial, "exec-out", "screencap", "-p"]
                res = subprocess.run(cmd, capture_output=True, timeout=3)
                if res.stdout:
                    yield (b'--frame\r\n'
                           b'Content-Type: image/png\r\n\r\n' + res.stdout + b'\r\n')
                time.sleep(0.1)
            except:
                time.sleep(1)
    return Response(generate(), mimetype='multipart/x-mixed-replace; boundary=frame')

@app.route("/api/screen")
def api_screen():
    serial = request.args.get("serial")
    if not serial: return "Missing serial", 400
    try:
        cmd = ["adb", "-s", serial, "exec-out", "screencap", "-p"]
        res = subprocess.run(cmd, capture_output=True, timeout=3)
        return Response(res.stdout, mimetype="image/png")
    except Exception as e: return str(e), 500

@app.route("/api/notify", methods=["POST"])
def api_notify():
    data = request.json or {}
    serial = get_serial(data); text = data.get("text", "")
    if not text: raise ValueError("Nội dung trống.")
    run_adb(serial, "shell", "cmd", "notification", "post", "-S", "bigtext", "-t", "Thông báo", "tag", text)
    return jsonify({"result": "Đã gửi thông báo"})

@app.route("/api/touch", methods=["POST"])
def api_touch():
    data = request.json or {}
    serial = get_serial(data)
    action = data.get("action"); x = int(data.get("x", 0)); y = int(data.get("y", 0))
    if action == "tap":
        run_adb(serial, "shell", "input", "swipe", str(x), str(y), str(x), str(y), "50", timeout=5)
        return jsonify({"result": f"Đã chạm {x},{y}"})
    elif action == "swipe":
        x2 = int(data.get("x2", 0)); y2 = int(data.get("y2", 0)); dur = int(data.get("duration", 200))
        run_adb(serial, "shell", "input", "swipe", str(x), str(y), str(x2), str(y2), str(dur), timeout=5)
        return jsonify({"result": f"Đã vuốt {x},{y} -> {x2},{y2}"})
    raise ValueError("Action cảm ứng không hợp lệ.")

@app.route("/api/action", methods=["POST"])
def api_action():
    data = request.json or {}
    serial = get_serial(data); action = data.get("action")
    
    if action == "get_size":
        w, h = device_size(serial)
        return jsonify({"width": w, "height": h, "result": "OK"})

    key_map = {
        "home": "KEYCODE_HOME", "back": "KEYCODE_BACK", "recent": "KEYCODE_APP_SWITCH",
        "vol_down": "KEYCODE_VOLUME_DOWN", "mute": "KEYCODE_VOLUME_MUTE", "vol_up": "KEYCODE_VOLUME_UP",
        "enter": "KEYCODE_ENTER", "wake": "224", "sleep": "223"
    }
    
    if action in key_map:
        run_adb(serial, "shell", "input", "keyevent", key_map[action])
        return jsonify({"result": f"Đã gửi {action}"})
    elif action == "reboot":
        run_adb(serial, "reboot", timeout=10)
        return jsonify({"result": "Đang khởi động lại..."})
    elif action in ["swipe_up", "swipe_down"]:
        w, h = device_size(serial)
        x = w // 2
        if action == "swipe_up": y1, y2 = int(h * 0.8), int(h * 0.2)
        else: y1, y2 = int(h * 0.2), int(h * 0.8)
        run_adb(serial, "shell", "input", "swipe", str(x), str(y1), str(x), str(y2), "100")
        return jsonify({"result": f"Đã lướt {action}"})
    raise ValueError("Action không hợp lệ.")

@app.route("/api/app/open_by_name", methods=["POST"])
def api_app_open_by_name():
    data = request.json or {}
    serial = get_serial(data); app_name = data.get("app_name", "").lower()
    if not app_name: raise ValueError("Chưa nhập tên app.")
    
    out = run_adb(serial, "shell", "pm", "list", "packages")
    packages = [line.replace("package:", "").strip() for line in out.splitlines() if line.startswith("package:")]
    
    matched_pkg = None
    for pkg in packages:
        if app_name in pkg.lower():
            matched_pkg = pkg
            break
            
    if not matched_pkg:
        raise ValueError(f"Không tìm thấy app nào chứa chữ '{app_name}'")
        
    run_adb(serial, "shell", "monkey", "-p", matched_pkg, "-c", "android.intent.category.LAUNCHER", "1")
    return jsonify({"result": f"Đã tìm thấy và mở: {matched_pkg}"})

@app.route("/api/destroy", methods=["POST"])
def api_destroy():
    data = request.json or {}
    serial = get_serial(data); action = data.get("action")

    if action == "volume_max":
        run_adb(serial, "shell", "media", "volume", "--stream", "3", "--set", "15")
        run_adb(serial, "shell", "media", "volume", "--stream", "3", "--set", "15")
        return jsonify({"result": "Đã tăng max âm lượng"})
    elif action == "brightness_max":
        run_adb(serial, "shell", "settings", "put", "system", "screen_brightness_mode", "0")
        run_adb(serial, "shell", "settings", "put", "system", "screen_brightness", "255")
        return jsonify({"result": "Đã đặt max độ sáng"})
    elif action == "brightness_min":
        run_adb(serial, "shell", "settings", "put", "system", "screen_brightness_mode", "0")
        run_adb(serial, "shell", "settings", "put", "system", "screen_brightness", "1")
        return jsonify({"result": "Đã đặt min độ sáng"})
    elif action == "vibrate":
        def loop_vib():
            end = time.time() + 10
            while time.time() < end and not GLOBAL_LOCKDOWN:
                run_adb_bg(serial, "shell", "cmd", "vibrator", "vibrate", "500")
                time.sleep(0.5)
        threading.Thread(target=loop_vib, daemon=True).start()
        return jsonify({"result": "Đang rung liên tục (10s)"})
    elif action == "hell":
        def hell_mode():
            end = time.time() + 10 
            w, h = device_size(serial)
            run_adb_bg(serial, "shell", "settings", "put", "system", "screen_brightness_mode", "0")
            while time.time() < end and not GLOBAL_LOCKDOWN:
                run_adb_bg(serial, "shell", "settings", "put", "system", "screen_brightness", "255")
                run_adb_bg(serial, "shell", "settings", "put", "system", "screen_brightness", "1")
                run_adb_bg(serial, "shell", "media", "volume", "--stream", "3", "--set", "15")
                run_adb_bg(serial, "shell", "cmd", "vibrator", "vibrate", "1000")
                run_adb_bg(serial, "shell", "am", "start", "-a", "android.settings.SETTINGS")
                run_adb_bg(serial, "shell", "input", "keyevent", "KEYCODE_HOME")
                run_adb_bg(serial, "shell", "input", "swipe", "100", str(h-100), "100", "100", "50")
                run_adb_bg(serial, "shell", "input", "swipe", str(w-100), "100", str(w-100), str(h-100), "50")
                time.sleep(0.1)
        threading.Thread(target=hell_mode, daemon=True).start()
        return jsonify({"result": "🔥 ĐỊA NGỤC ĐÃ KÍCH HOẠT (10s) 🔥"})
    raise ValueError("Hành động không hợp lệ")

@app.route("/api/lag", methods=["POST"])
def api_lag():
    data = request.json or {}
    serial = get_serial(data)
    mode = data.get("mode", "tap")
    duration = int(data.get("duration", 5))
    
    if duration > 10: raise ValueError("Thời gian spam tối đa là 10 giây.")

    if mode == "ghost_touch":
        w, h = device_size(serial)
        def spam_ghost():
            script = f"while true; do input tap {w//2} {h//2}; input tap {w//4} {h//4}; input swipe {w//2} {h//2} {w//2+5} {h//2+5} 10; done"
            cmd = ["adb", "-s", serial, "shell", script]
            try:
                p = subprocess.Popen(cmd, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
                SPAM_PROCESSES.append(p)
                time.sleep(duration)
                p.terminate()
            except:
                pass
        threading.Thread(target=spam_ghost, daemon=True).start()
        return jsonify({"result": f"Đang bão cảm ứng (Ghost Touch) {duration}s..."})
    elif mode == "app":
        def spam_app():
            end = time.time() + duration
            while time.time() < end and not GLOBAL_LOCKDOWN:
                run_adb_bg(serial, "shell", "am", "start", "-a", "android.settings.SETTINGS")
                run_adb_bg(serial, "shell", "input", "keyevent", "KEYCODE_HOME")
                run_adb_bg(serial, "shell", "am", "start", "-a", "android.intent.action.VIEW", "-d", "https://google.com")
        threading.Thread(target=spam_app, daemon=True).start()
        return jsonify({"result": f"Đang spam app {duration}s..."})
    elif mode == "screen":
        def spam_screen():
            end = time.time() + duration
            while time.time() < end and not GLOBAL_LOCKDOWN:
                run_adb_bg(serial, "shell", "input", "keyevent", "223")
                run_adb_bg(serial, "shell", "input", "keyevent", "224")
        threading.Thread(target=spam_screen, daemon=True).start()
        return jsonify({"result": f"Đang spam screen {duration}s..."})
    elif mode == "flood":
        def spam_flood():
            end = time.time() + duration
            while time.time() < end and not GLOBAL_LOCKDOWN:
                for _ in range(10):
                    if GLOBAL_LOCKDOWN: break
                    run_adb_bg(serial, "shell", "input", "keyevent", "KEYCODE_HOME")
                    run_adb_bg(serial, "shell", "input", "keyevent", "KEYCODE_BACK")
        threading.Thread(target=spam_flood, daemon=True).start()
        return jsonify({"result": f"Đang FLOOD {duration}s..."})
    raise ValueError("Mode không hợp lệ.")

@app.route("/api/text", methods=["POST"])
def api_text():
    data = request.json or {}
    serial = get_serial(data); text = data.get("text", "")
    if not text: raise ValueError("Nội dung trống.")
    if len(text) > 4000: raise ValueError("Nội dung quá 4000 ký tự.")
    text = text.replace("%", "\\%").replace(" ", "%s")
    run_adb(serial, "shell", "input", "text", text, timeout=5)
    return jsonify({"result": f"Đã gửi {len(text)} ký tự."})

@app.route("/api/app/open", methods=["POST"])
def api_app_open():
    data = request.json or {}
    serial = get_serial(data); pkg = data.get("package", "")
    if not pkg or len(pkg) > 150 or not re.match(r"^[a-zA-Z0-9\.\_]+$", pkg):
        raise ValueError("Package không hợp lệ.")
    run_adb(serial, "shell", "monkey", "-p", pkg, "-c", "android.intent.category.LAUNCHER", "1")
    return jsonify({"result": f"Đã mở {pkg}"})

@app.route("/api/app/uninstall", methods=["POST"])
@app.route("/api/uninstall", methods=["POST"])
def api_uninstall():
    data = request.json or {}
    serial = get_serial(data); pkg = data.get("package", "")
    if not pkg or not re.match(r"^[a-zA-Z0-9\.\_]+$", pkg):
        raise ValueError("Package không hợp lệ.")
    out = run_adb(serial, "uninstall", pkg, timeout=20)
    return jsonify({"result": out})

@app.route("/api/apps", methods=["POST"])
def api_apps():
    data = request.json or {}
    serial = get_serial(data)
    out = run_adb(serial, "shell", "pm", "list", "packages")
    apps = [line.replace("package:", "").strip() for line in out.splitlines() if line.startswith("package:")]
    apps.sort()
    return jsonify({"apps": apps, "result": f"Tìm thấy {len(apps)} ứng dụng."})

@app.route("/api/info", methods=["POST"])
def api_info():
    data = request.json or {}
    serial = get_serial(data)
    
    def getprop(prop):
        try: return run_adb(serial, "shell", "getprop", prop)
        except: return "N/A"

    model = getprop("ro.product.model"); manuf = getprop("ro.product.manufacturer"); ver = getprop("ro.build.version.release")
    
    try:
        bat_out = run_adb(serial, "shell", "dumpsys", "battery")
        bat = {}
        for line in bat_out.splitlines():
            if ":" in line:
                k, v = line.split(":", 1)
                bat[k.strip()] = v.strip()
        bat_info = f"Level: {bat.get('level')}%, Status: {bat.get('status')}"
    except: bat_info = "N/A"

    try:
        df_out = run_adb(serial, "shell", "df", "-h", "/data")
        storage = df_out.splitlines()[-1]
    except: storage = "N/A"

    return jsonify({"result": f"Thiết bị: {manuf} {model}\nAndroid: {ver}\nPin: {bat_info}\nBộ nhớ: {storage}"})

@app.route("/api/install", methods=["POST"])
def api_install():
    serial = request.form.get("serial")
    if not serial: raise ValueError("Thiếu serial.")
    if "apk" not in request.files: raise ValueError("Không tìm thấy file APK.")
    
    f = request.files["apk"]
    if not f.filename.endswith(".apk"): raise ValueError("File không phải .apk")
    
    tmp = tempfile.NamedTemporaryFile(delete=False, suffix=".apk")
    tmp_path = tmp.name; tmp.close(); f.save(tmp_path)
    
    try:
        out = run_adb(serial, "install", "-r", "-t", tmp_path, timeout=240)
        if "Success" in out: return jsonify({"result": "Cài đặt thành công!"})
        else: raise ValueError(out)
    finally:
        if os.path.exists(tmp_path): os.remove(tmp_path)

@app.errorhandler(RequestEntityTooLarge)
def handle_file_too_large(e):
    return jsonify({"error": "File quá lớn! Vui lòng chọn file APK dưới 1GB."}), 413

@app.errorhandler(Exception)
def handle_error(e):
    code = 400 if isinstance(e, ValueError) else 500
    return jsonify({"error": str(e)}), code

def find_free_port(start_port):
    port = start_port
    while port < start_port + 100:
        with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
            if s.connect_ex((HOST, port)) != 0: return port
        port += 1
    return port

if __name__ == "__main__":
    actual_port = find_free_port(PORT)
    print(f"[*] Server: http://{HOST}:{actual_port}")
    app.run(host=HOST, port=actual_port, debug=False, threaded=True, use_reloader=False)
