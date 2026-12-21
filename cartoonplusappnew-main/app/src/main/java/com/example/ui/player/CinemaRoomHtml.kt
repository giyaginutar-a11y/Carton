package com.example.ui.player

import com.example.data.model.Cinema3DQuality

internal fun createCinemaRoomHtml(quality: Cinema3DQuality = Cinema3DQuality.MEDIUM): String {
  val qualityKey = quality.storageKey
  return """
<!doctype html>
<html lang="id">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1, user-scalable=no">
<style>
html, body { width:100%; height:100%; margin:0; overflow:hidden; background:#080705; }
body { font-family:Arial,sans-serif; touch-action:none; }
#cinema, #webgl-layer, #css3d-layer { position:fixed; inset:0; width:100%; height:100%; }
#webgl-layer { z-index:1; pointer-events:none; }
#css3d-layer { z-index:2; overflow:hidden; pointer-events:none; }
#css3d-layer.iframe-interact,
#css3d-layer.iframe-interact iframe { pointer-events:auto; }
#cinema-screen-card {
  position:relative; width:1280px; height:620px; overflow:hidden; background:#000;
}
#cinema-screen-frame {
  position:absolute; inset:0; display:block; width:100%; height:100%; border:0; background:#000;
}
#seat-info {
  position:fixed; z-index:2; right:16px; top:17px; padding:8px 12px;
  color:#f8d78d; font-size:11px; background:rgba(16,12,5,.72);
  border:1px solid rgba(255,204,102,.3); border-radius:12px;
}
</style>
</head>
<body>
<div id="cinema"></div>
<div id="seat-info">BARIS E • KURSI 8</div>
<script type="importmap">
{"imports":{"three":"https://cdn.jsdelivr.net/npm/three@0.128.0/build/three.module.js"}}
</script>
<script type="module">
import * as THREE from 'https://cdn.jsdelivr.net/npm/three@0.128.0/build/three.module.js';
import { CSS3DObject, CSS3DRenderer } from 'https://cdn.jsdelivr.net/npm/three@0.128.0/examples/jsm/renderers/CSS3DRenderer.js';
(function () {
  const RENDER_QUALITY = "$qualityKey";
  const QUALITY_PROFILES = {
    low: {
      antialias:false, maxPixelRatio:0.85, shadows:false, shadowMapSize:512,
      frameInterval:1000 / 30, powerPreference:'low-power'
    },
    medium: {
      antialias:false, maxPixelRatio:1.15, shadows:true, shadowMapSize:768,
      frameInterval:1000 / 40, powerPreference:'default'
    },
    high: {
      antialias:true, maxPixelRatio:1.6, shadows:true, shadowMapSize:1024,
      frameInterval:1000 / 60, powerPreference:'high-performance'
    }
  };
  const QUALITY = QUALITY_PROFILES[RENDER_QUALITY] || QUALITY_PROFILES.medium;
  const host = document.getElementById('cinema');
  const webglLayer = document.createElement('div');
  webglLayer.id = 'webgl-layer';
  host.appendChild(webglLayer);
  const css3dLayer = document.createElement('div');
  css3dLayer.id = 'css3d-layer';
  host.appendChild(css3dLayer);
  const ROWS = ['A','B','C','D','E','F','G','H'];
  const SEAT_COLUMNS = [-8.4, -7.45, -6.5, -5.55, -4.6, -3.65, -2.7, -1.75, 1.75, 2.7, 3.65, 4.6, 5.55, 6.5, 7.45, 8.4];
  const COLS = SEAT_COLUMNS.length;
  const SCREEN_CENTER_Z = -7.6;
  const scene = new THREE.Scene();
  scene.background = new THREE.Color(0x040301);
  scene.fog = new THREE.FogExp2(0x040301, 0.02);
  const cssScene = new THREE.Scene();
  const partyViewersGroup = new THREE.Group();
  scene.add(partyViewersGroup);
  const partyViewerMap = new Map();
  let partyViewerNamesVisible =
    typeof window.__pendingCinemaViewerNamesVisible === 'boolean'
      ? window.__pendingCinemaViewerNamesVisible
      : true;
  window.__pendingCinemaPartyViewers = Array.isArray(window.__pendingCinemaPartyViewers)
    ? window.__pendingCinemaPartyViewers
    : [];

  const camera = new THREE.PerspectiveCamera(74, innerWidth / innerHeight, 0.1, 100);
  const renderer = new THREE.WebGLRenderer({
    antialias:QUALITY.antialias,
    alpha:false,
    powerPreference:QUALITY.powerPreference
  });
  renderer.setPixelRatio(Math.min(devicePixelRatio || 1, QUALITY.maxPixelRatio));
  renderer.setSize(innerWidth, innerHeight);
  renderer.shadowMap.enabled = QUALITY.shadows;
  renderer.shadowMap.type = THREE.PCFSoftShadowMap;
  renderer.toneMapping = THREE.ACESFilmicToneMapping;
  renderer.toneMappingExposure = 0.92;
  renderer.xr.enabled = true;
  webglLayer.appendChild(renderer.domElement);

  const css3dRenderer = new CSS3DRenderer();
  css3dRenderer.setSize(innerWidth, innerHeight);
  css3dLayer.appendChild(css3dRenderer.domElement);

  const screenCard = document.createElement('div');
  screenCard.id = 'cinema-screen-card';
  const screenFrame = document.createElement('iframe');
  screenFrame.id = 'cinema-screen-frame';
  screenFrame.setAttribute('allow', 'accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; fullscreen');
  screenFrame.setAttribute('allowfullscreen', '');
  screenCard.appendChild(screenFrame);
  const cssScreenObject = new CSS3DObject(screenCard);
  cssScreenObject.position.set(0, 5.8, SCREEN_CENTER_Z + 0.06);
  cssScreenObject.scale.set(18.2 / 1280, 8.8 / 620, 1);
  cssScene.add(cssScreenObject);

  let cinemaStreamUrl = '';
  window.__cinemaIframeLoaded = false;
  window.__cinemaPlayerState = null;
  window.__cinemaSubtitleTracks = '';
  window.addEventListener('message', event => {
    const message = event.data;
    if (event.source !== screenFrame.contentWindow ||
        !message ||
        message.channel !== 'cartoonplus-cinema-player' ||
        message.type !== 'state') return;
    window.__cinemaPlayerState = message;
    window.__cinemaSubtitleTracks = String(message.subtitles || '');
  });
  window.sendCinemaPlayerCommand = function (action, payload) {
    if (!screenFrame.contentWindow) return false;
    let parsedPayload = payload || {};
    if (typeof parsedPayload === 'string') {
      try {
        parsedPayload = JSON.parse(parsedPayload);
      } catch (error) {
        parsedPayload = {};
      }
    }
    screenFrame.contentWindow.postMessage({
      channel:'cartoonplus-cinema-player',
      type:'command',
      action:String(action || ''),
      payload:parsedPayload
    }, '*');
    return true;
  };
  screenFrame.addEventListener('load', () => {
    window.__cinemaIframeLoaded = cinemaStreamUrl.length > 0;
  });
  window.setCinemaStreamUrl = function (url) {
    const nextUrl = String(url || '').trim();
    if (!nextUrl || nextUrl === cinemaStreamUrl) return;
    cinemaStreamUrl = nextUrl;
    window.__cinemaIframeLoaded = false;
    window.__cinemaPlayerState = null;
    window.__cinemaSubtitleTracks = '';
    screenFrame.src = nextUrl;
  };
  window.setCinemaIframeInteractive = function (enabled) {
    css3dLayer.classList.toggle('iframe-interact', Boolean(enabled));
  };

  const ambientLight = new THREE.AmbientLight(0x241707, 0.33);
  scene.add(ambientLight);
  const ceilingLights = [];
  const screenBounceLight = new THREE.PointLight(0xffb703, 2.2, 36, 1.3);
  screenBounceLight.position.set(0, 5.8, SCREEN_CENTER_Z + 4.1);
  scene.add(screenBounceLight);

  function createCinemaTextures() {
    const carpetCanvas = document.createElement('canvas');
    carpetCanvas.width = 512;
    carpetCanvas.height = 512;
    const carpetContext = carpetCanvas.getContext('2d');
    carpetContext.fillStyle = '#090602';
    carpetContext.fillRect(0, 0, 512, 512);
    for (let i = 0; i < 3200; i++) {
      carpetContext.fillStyle = Math.random() > 0.5
        ? 'rgba(217,119,6,0.03)'
        : 'rgba(0,0,0,0.35)';
      carpetContext.fillRect(Math.random() * 512, Math.random() * 512, 2, 2);
    }
    carpetContext.strokeStyle = '#683b04';
    carpetContext.lineWidth = 2.5;
    for (let x = 0; x <= 512; x += 128) {
      for (let y = 0; y <= 512; y += 128) {
        carpetContext.beginPath();
        carpetContext.moveTo(x, y - 46);
        carpetContext.lineTo(x + 46, y);
        carpetContext.lineTo(x, y + 46);
        carpetContext.lineTo(x - 46, y);
        carpetContext.closePath();
        carpetContext.stroke();
        carpetContext.strokeStyle = 'rgba(180,110,12,0.28)';
        carpetContext.lineWidth = 1.5;
        carpetContext.beginPath();
        carpetContext.arc(x, y, 20, 0, Math.PI * 2);
        carpetContext.stroke();
        carpetContext.strokeStyle = '#683b04';
        carpetContext.lineWidth = 2.5;
      }
    }

    const wallCanvas = document.createElement('canvas');
    wallCanvas.width = wallCanvas.height = 256;
    const wallContext = wallCanvas.getContext('2d');
    wallContext.fillStyle = '#100a03';
    wallContext.fillRect(0, 0, 256, 256);
    for (let x = 0; x < 256; x += 16) {
      const gradient = wallContext.createLinearGradient(x, 0, x + 14, 0);
      gradient.addColorStop(0, '#080502');
      gradient.addColorStop(0.45, '#221506');
      gradient.addColorStop(0.75, '#332008');
      gradient.addColorStop(1, '#060401');
      wallContext.fillStyle = gradient;
      wallContext.fillRect(x, 0, 14, 256);
    }

    const velvetCanvas = document.createElement('canvas');
    velvetCanvas.width = velvetCanvas.height = 256;
    const velvetContext = velvetCanvas.getContext('2d');
    velvetContext.fillStyle = '#4c2c05';
    velvetContext.fillRect(0, 0, 256, 256);
    for (let i = 0; i < 4500; i++) {
      velvetContext.fillStyle = Math.random() > 0.5
        ? 'rgba(245,158,11,0.05)'
        : 'rgba(14,6,1,0.28)';
      velvetContext.fillRect(Math.random() * 256, Math.random() * 256, 2, 2);
    }
    velvetContext.strokeStyle = 'rgba(18,8,1,0.72)';
    velvetContext.lineWidth = 3;
    [64, 128, 192].forEach(x => {
      velvetContext.beginPath();
      velvetContext.moveTo(x, 0);
      velvetContext.lineTo(x, 256);
      velvetContext.stroke();
    });

    const acousticCanvas = document.createElement('canvas');
    acousticCanvas.width = acousticCanvas.height = 256;
    const acousticContext = acousticCanvas.getContext('2d');
    acousticContext.fillStyle = '#090704';
    acousticContext.fillRect(0, 0, 256, 256);
    acousticContext.fillStyle = '#030201';
    for (let x = 8; x < 256; x += 12) {
      for (let y = 8; y < 256; y += 12) {
        acousticContext.beginPath();
        acousticContext.arc(x, y, 1.3, 0, Math.PI * 2);
        acousticContext.fill();
      }
    }
    acousticContext.strokeStyle = '#161009';
    acousticContext.lineWidth = 4;
    acousticContext.strokeRect(0, 0, 256, 256);

    const carpet = new THREE.CanvasTexture(carpetCanvas);
    carpet.wrapS = carpet.wrapT = THREE.RepeatWrapping;
    carpet.repeat.set(12, 18);
    const wall = new THREE.CanvasTexture(wallCanvas);
    wall.wrapS = wall.wrapT = THREE.RepeatWrapping;
    wall.repeat.set(16, 4);
    const acoustic = new THREE.CanvasTexture(acousticCanvas);
    acoustic.wrapS = acoustic.wrapT = THREE.RepeatWrapping;
    acoustic.repeat.set(16, 20);
    const velvet = new THREE.CanvasTexture(velvetCanvas);
    return { carpet, wall, acoustic, velvet };
  }

  function createRowLabelTexture(letter) {
    const canvas = document.createElement('canvas');
    canvas.width = canvas.height = 128;
    const context = canvas.getContext('2d');
    context.fillStyle = '#140c03';
    context.fillRect(0, 0, 128, 128);
    context.strokeStyle = '#d97706';
    context.lineWidth = 6;
    context.strokeRect(10, 10, 108, 108);
    context.fillStyle = '#fbbf24';
    context.font = 'bold 64px Arial, sans-serif';
    context.textAlign = 'center';
    context.textBaseline = 'middle';
    context.fillText(letter, 64, 67);
    return new THREE.CanvasTexture(canvas);
  }

  const cinemaTextures = createCinemaTextures();
  const wallMat = new THREE.MeshStandardMaterial({
    map:cinemaTextures.wall, roughness:0.8, metalness:0.1
  });
  const carpetMat = new THREE.MeshStandardMaterial({
    map:cinemaTextures.carpet, roughness:0.9, metalness:0.06
  });
  const velvetMat = new THREE.MeshStandardMaterial({
    map:cinemaTextures.velvet, roughness:0.78, metalness:0.04
  });
  function addBox(parent, geometry, material, x, y, z, castShadow) {
    const mesh = new THREE.Mesh(geometry, material);
    mesh.position.set(x, y, z);
    mesh.castShadow = castShadow !== false;
    mesh.receiveShadow = true;
    parent.add(mesh);
    return mesh;
  }
  function box(parent, material, x, y, z, sx, sy, sz) {
    return addBox(parent, new THREE.BoxGeometry(sx, sy, sz), material, x, y, z);
  }

  const floor = new THREE.Mesh(new THREE.PlaneGeometry(28, 36), carpetMat);
  floor.rotation.x = -Math.PI / 2;
  floor.position.set(0, 0, 0);
  floor.receiveShadow = true;
  scene.add(floor);
  const ceiling = new THREE.Mesh(
    new THREE.PlaneGeometry(28, 36),
    new THREE.MeshStandardMaterial({
      map:cinemaTextures.acoustic, roughness:0.92, metalness:0.06
    })
  );
  ceiling.rotation.x = Math.PI / 2;
  ceiling.position.set(0, 14.5, 0);
  scene.add(ceiling);

  const darkBronzeMat = new THREE.MeshStandardMaterial({
    color:0x100b04, roughness:0.58, metalness:0.5
  });
  const frontWall = new THREE.Mesh(new THREE.PlaneGeometry(28, 14.5), darkBronzeMat);
  frontWall.position.set(0, 7.25, -18);
  scene.add(frontWall);
  const backWall = new THREE.Mesh(new THREE.PlaneGeometry(28, 14.5), wallMat);
  backWall.rotation.y = Math.PI;
  backWall.position.set(0, 7.25, 18);
  scene.add(backWall);
  const leftWall = new THREE.Mesh(new THREE.PlaneGeometry(36, 14.5), wallMat);
  leftWall.rotation.y = Math.PI / 2;
  leftWall.position.set(-14, 7.25, 0);
  scene.add(leftWall);
  const rightWall = new THREE.Mesh(new THREE.PlaneGeometry(36, 14.5), wallMat);
  rightWall.rotation.y = -Math.PI / 2;
  rightWall.position.set(14, 7.25, 0);
  scene.add(rightWall);

  const brushedGoldMat = new THREE.MeshStandardMaterial({
    color:0xa67607, roughness:0.38, metalness:0.75
  });
  const soffitMat = new THREE.MeshStandardMaterial({ color:0x0b0804, roughness:0.85 });
  const baffleMat = new THREE.MeshStandardMaterial({ color:0x100b05, roughness:0.88 });
  const hvacMat = new THREE.MeshStandardMaterial({ color:0x1e1a15, roughness:0.52, metalness:0.62 });
  const goldLedMat = new THREE.MeshBasicMaterial({ color:0xb47b06 });
  const ceilingBaffleMat = new THREE.MeshStandardMaterial({
    map:cinemaTextures.acoustic, roughness:0.92, metalness:0.06
  });
  [-11.5, -4.5, 2.5, 9.5, 15.5].forEach(z => {
    box(scene, soffitMat, 0, 14.29, z, 22.4, 0.42, 5.4);
    [-11.05, 11.05].forEach(x => {
      box(scene, goldLedMat, x, 14.06, z, 0.1, 0.08, 5.1);
    });
    [-2.56, 2.56].forEach(offset => {
      box(scene, goldLedMat, 0, 14.06, z + offset, 22, 0.08, 0.1);
    });
    box(scene, ceilingBaffleMat, 0, 14.4, z, 20.6, 0.2, 4.5);
    [-7.5, -2.5, 2.5, 7.5].forEach(x => {
      box(scene, baffleMat, x, 14.24, z, 0.14, 0.32, 4.2);
    });
  });
  [-9.8, 0, 9.8].forEach(x => {
    box(scene, darkBronzeMat, x, 14.24, 0, 0.34, 0.52, 34);
    box(scene, brushedGoldMat, x, 13.98, 0, 0.38, 0.05, 34);
  });
  [-5.2, 5.2].forEach(z => {
    [-4.5, 7.5].forEach(x => {
      box(scene, hvacMat, x, 14.18, z, 1.7, 0.26, 0.9);
      for (let offset = -0.32; offset <= 0.32; offset += 0.16) {
        box(scene, brushedGoldMat, x, 14.05, z + offset, 1.5, 0.04, 0.05);
      }
    });
  });
  [-13, -6.5, 0, 6.5, 13].forEach(z => {
    [-1, 1].forEach(side => {
      box(scene, darkBronzeMat, side * 13.65, 7.05, z, 0.7, 14.1, 1.35);
      box(scene, goldLedMat, side * 13.28, 7.25, z, 0.08, 12.9, 0.12);
    });
  });

  box(scene, brushedGoldMat, 0, 9.2, 17.85, 5.6, 2.2, 0.35);
  const boothGlassMat = new THREE.MeshStandardMaterial({
    color:0x161108, roughness:0.15, metalness:0.85
  });
  const boothGlass = new THREE.Mesh(new THREE.PlaneGeometry(5.1, 1.75), boothGlassMat);
  boothGlass.position.set(0, 9.2, 17.66);
  boothGlass.rotation.y = Math.PI;
  scene.add(boothGlass);
  const balconyDeck = box(scene, darkBronzeMat, 0, 5.8, 14.25, 26.8, 0.7, 7.5);
  balconyDeck.castShadow = true;
  box(scene, brushedGoldMat, 0, 6.6, 10.6, 26.6, 0.95, 0.22);
  box(scene, goldLedMat, 0, 6.18, 10.72, 26.4, 0.08, 0.08);

  const downlightCoords = [
    [-6.5, 13.7, -8], [0, 13.7, -8], [6.5, 13.7, -8],
    [-6.5, 13.7, 2], [0, 13.7, 2], [6.5, 13.7, 2],
    [-6.5, 13.7, 12], [0, 13.7, 12], [6.5, 13.7, 12]
  ];
  downlightCoords.forEach(([x, y, z]) => {
    const light = new THREE.PointLight(0xffa726, 0.32, 20, 1.8);
    light.position.set(x, y, z);
    scene.add(light);
    ceilingLights.push(light);
    const trimRing = new THREE.Mesh(
      new THREE.CylinderGeometry(0.38, 0.38, 0.08, 20), brushedGoldMat
    );
    trimRing.position.set(x, 13.86, z);
    scene.add(trimRing);
    const bulb = new THREE.Mesh(
      new THREE.CylinderGeometry(0.28, 0.28, 0.09, 20),
      new THREE.MeshBasicMaterial({ color:0xa67808 })
    );
    bulb.position.set(x, 13.85, z);
    scene.add(bulb);
  });

  const screenGroup = new THREE.Group();
  screenGroup.position.set(0, 5.8, SCREEN_CENTER_Z);
  const outerFrame = box(screenGroup, brushedGoldMat, 0, 0, -0.26, 19.6, 10.2, 0.45);
  const innerBezel = box(screenGroup, darkBronzeMat, 0, 0, -0.16, 18.8, 9.4, 0.35);
  outerFrame.castShadow = innerBezel.castShadow = false;
  const screenBacking = new THREE.Mesh(
    new THREE.PlaneGeometry(18.2, 8.8, 36, 16),
    new THREE.MeshBasicMaterial({ color:0x050505, side:THREE.DoubleSide })
  );
  const backingPositions = screenBacking.geometry.attributes.position;
  for (let i = 0; i < backingPositions.count; i++) {
    const x = backingPositions.getX(i) / 9.1;
    backingPositions.setZ(i, -x * x * 0.85);
  }
  screenBacking.geometry.computeVertexNormals();
  screenGroup.add(screenBacking);
  scene.add(screenGroup);

  const projectorBeamGeometry = new THREE.CylinderGeometry(0.65, 7.2, 29.5, 24, 1, true);
  projectorBeamGeometry.rotateX(Math.PI / 2);
  const projectorBeam = new THREE.Mesh(
    projectorBeamGeometry,
    new THREE.MeshBasicMaterial({
      color:0xffd166,
      transparent:true, opacity:0.022,
      side:THREE.DoubleSide,
      depthWrite:false
    })
  );
  projectorBeam.position.set(0, 7.6, 1.2);
  projectorBeam.lookAt(0, 5.8, SCREEN_CENTER_Z);
  scene.add(projectorBeam);

  const seatShellMat = new THREE.MeshStandardMaterial({
    color:0x0a0704, roughness:0.62, metalness:0.28
  });
  const armrestPadMat = new THREE.MeshStandardMaterial({
    color:0x120b05, roughness:0.72, metalness:0.12
  });
  const cupHolderMat = new THREE.MeshStandardMaterial({
    color:0x040302, roughness:0.35, metalness:0.75
  });
  const riserMat = new THREE.MeshStandardMaterial({ color:0x090603, roughness:0.9 });
  const seatMap = new Map();
  const seatHitBoxes = [];
  const auditorium = new THREE.Group();
  function createCinemaChair(rowLetter) {
    const chair = new THREE.Group();
    const seatMaterial = velvetMat.clone();
    addBox(chair, new THREE.BoxGeometry(0.68, 0.06, 0.42), seatShellMat, 0, 0.03, 0.08);
    [-0.36, 0.36].forEach(x => {
      addBox(chair, new THREE.BoxGeometry(0.08, 0.68, 0.24), seatShellMat, x, 0.36, 0.12);
    });
    const seatBase = addBox(chair, new THREE.BoxGeometry(0.76, 0.18, 0.66), seatMaterial, 0, 0.46, -0.02);
    seatBase.rotation.x = -0.05;
    const frontBolster = new THREE.Mesh(
      new THREE.CylinderGeometry(0.09, 0.09, 0.76, 16), seatMaterial
    );
    frontBolster.rotation.z = Math.PI / 2;
    frontBolster.position.set(0, 0.44, -0.35);
    chair.add(frontBolster);

    const backrest = new THREE.Group();
    backrest.position.set(0, 0.52, 0.28);
    backrest.rotation.x = -0.18;
    chair.add(backrest);
    addBox(backrest, new THREE.BoxGeometry(0.78, 1.06, 0.08), seatShellMat, 0, 0.53, 0.06);
    addBox(backrest, new THREE.BoxGeometry(0.80, 1.08, 0.04), brushedGoldMat, 0, 0.53, 0.02);
    addBox(backrest, new THREE.BoxGeometry(0.74, 0.88, 0.14), seatMaterial, 0, 0.48, -0.03);
    [-0.33, 0.33].forEach(x => {
      const wing = addBox(backrest, new THREE.BoxGeometry(0.11, 0.84, 0.17), seatMaterial, x, 0.48, -0.05);
      wing.rotation.y = x < 0 ? 0.18 : -0.18;
    });
    const headrest = addBox(backrest, new THREE.BoxGeometry(0.64, 0.24, 0.18), seatMaterial, 0, 0.98, -0.06);
    headrest.rotation.x = 0.08;

    [-0.43, 0.43].forEach((x, index) => {
      addBox(chair, new THREE.BoxGeometry(0.12, 0.12, 0.68), armrestPadMat, x, 0.72, -0.02);
      const cupRim = new THREE.Mesh(
        new THREE.CylinderGeometry(0.052, 0.048, 0.04, 16), brushedGoldMat
      );
      cupRim.position.set(x, 0.77, -0.28);
      chair.add(cupRim);
      const cupHole = new THREE.Mesh(
        new THREE.CylinderGeometry(0.044, 0.04, 0.045, 16), cupHolderMat
      );
      cupHole.position.set(x, 0.772, -0.28);
      chair.add(cupHole);

      if (rowLetter) {
        const plate = new THREE.Mesh(
          new THREE.PlaneGeometry(0.11, 0.11),
          new THREE.MeshBasicMaterial({ map:createRowLabelTexture(rowLetter) })
        );
        plate.position.set(x + (x > 0 ? 0.062 : -0.062), 0.56, -0.24);
        plate.rotation.y = x > 0 ? Math.PI / 2 : -Math.PI / 2;
        chair.add(plate);
      }
    });
    return { chair, seatMaterial };
  }

  ROWS.forEach((rowName, rowIndex) => {
    const rowY = rowIndex * 0.42;
    const rowZ = 2.2 + rowIndex * 1.65;
    const riser = box(
      auditorium, riserMat, 0, (rowY - 0.2) / 2, rowZ + 0.2,
      24.5, Math.max(0.2, rowY + 0.2), 1.65
    );
    const stepLight = box(auditorium, goldLedMat, 0, rowY + 0.02, rowZ - 0.6, 24.2, 0.045, 0.05);
    riser.castShadow = true;
    stepLight.castShadow = false;

    SEAT_COLUMNS.forEach((x, colIndex) => {
      const col = colIndex + 1;
      const id = rowName + col;
      const { chair, seatMaterial } = createCinemaChair(
        colIndex === 7 || colIndex === 8 ? rowName : null
      );
      chair.position.set(x, rowY, rowZ);
      const hitBox = new THREE.Mesh(
        new THREE.BoxGeometry(1.0, 1.75, 1.1),
        new THREE.MeshBasicMaterial({ visible:false })
      );
      hitBox.position.set(0, 0.88, 0.1);
      hitBox.userData.seatId = id;
      chair.add(hitBox);
      auditorium.add(chair);
      const eyePos = new THREE.Vector3(x, rowY + 1.44, rowZ - 0.32);
      const isSweetSpot = rowIndex >= 2 && rowIndex <= 4 && col >= 8 && col <= 9;
      seatMap.set(id, { id, rowName, col, eyePos, group:chair, seatMaterial, isSweetSpot });
      seatHitBoxes.push(hitBox);
    });
  });
  scene.add(auditorium);

  [-6.6, -5.65, -4.7, -3.75, -2.8, -1.85, 1.85, 2.8, 3.75, 4.7, 5.65, 6.6].forEach(x => {
    const { chair } = createCinemaChair(null);
    chair.position.set(x, 6.15, 13.6);
    auditorium.add(chair);
  });

  const cameraTarget = new THREE.Vector3(0, 5.8, SCREEN_CENTER_Z);
  let cameraMode = 'seated';
  let selectedSeatId = 'E8';
  let selectedSeat = null;
  let yaw = 0;
  let pitch = 0;
  let gyroEnabled = false;
  let nativeGyroActive = false;
  let gyroHasData = false;
  let gyroNeedsRecenter = true;
  let screenOrientationAngle = 0;
  let filteredAlpha = 0;
  let filteredBeta = 0;
  let filteredGamma = 0;
  let hasFilteredAngles = false;
  let gyroYawOffset = 0;
  let targetGyroYawOffset = 0;
  const targetGyroQuat = new THREE.Quaternion();
  const smoothedGyroQuat = new THREE.Quaternion();
  let hasSmoothedGyroQuat = false;
  let lastGyroEventTime = 0;
  const gyroEuler = new THREE.Euler();
  const gyroQ0 = new THREE.Quaternion();
  const gyroQ1 = new THREE.Quaternion(-Math.sqrt(0.5), 0, 0, Math.sqrt(0.5));
  const gyroYAxis = new THREE.Vector3(0, 1, 0);
  const gyroZAxis = new THREE.Vector3(0, 0, 1);
  const gyroYawQuat = new THREE.Quaternion();
  const gyroForward = new THREE.Vector3();
  const gyroLookTarget = new THREE.Vector3();
  let dragging = false;
  let lastX = 0;
  let lastY = 0;

  function refreshSeatMaterials() {
    seatMap.forEach(seat => {
      if (seat.id === selectedSeatId) {
        seat.seatMaterial.color.setHex(0xffffff);
        seat.seatMaterial.emissive.setHex(0x6e3d08);
        seat.seatMaterial.emissiveIntensity = 0.12;
      } else {
        seat.seatMaterial.color.setHex(0xffffff);
        seat.seatMaterial.emissive.setHex(0x000000);
        seat.seatMaterial.emissiveIntensity = 0;
      }
    });
  }

  function selectSeat(rowIndex, colIndex) {
    const row = Math.max(0, Math.min(ROWS.length - 1, Math.round(Number(rowIndex) || 0)));
    const col = Math.max(1, Math.min(COLS, Math.round(Number(colIndex) || 1)));
    const nextSeatId = ROWS[row] + col;
    if (nextSeatId === selectedSeatId && selectedSeat) return;
    selectedSeatId = nextSeatId;
    selectedSeat = seatMap.get(selectedSeatId);
    if (!selectedSeat) return;
    yaw = 0;
    pitch = 0;
    window.__cinemaGyroRoll = 0;
    document.getElementById('seat-info').textContent =
      'BARIS ' + selectedSeat.rowName + ' • KURSI ' + selectedSeat.col +
      (selectedSeat.isSweetSpot ? ' • SWEET SPOT' : '');
    refreshSeatMaterials();
  }
  window.setCinemaSeat = function (rowIndex, colIndex) {
    selectSeat(rowIndex, colIndex);
  };

  window.setCinemaViewAngles = function (nextYaw, nextPitch) {
    yaw = THREE.MathUtils.clamp(Number(nextYaw) || 0, -0.85, 0.85);
    pitch = THREE.MathUtils.clamp(Number(nextPitch) || 0, -0.38, 0.38);
    window.__cinemaGyroRoll = 0;
  };

  function shortestGyroAngleDelta(current, target) {
    const fullTurn = Math.PI * 2;
    let delta = (target - current) % fullTurn;
    if (delta > Math.PI) delta -= fullTurn;
    if (delta < -Math.PI) delta += fullTurn;
    return delta;
  }

  function updateCinemaScreenOrientation() {
    if (screen.orientation && typeof screen.orientation.angle === 'number') {
      screenOrientationAngle = THREE.MathUtils.degToRad(screen.orientation.angle);
    } else if (typeof window.orientation === 'number') {
      screenOrientationAngle = THREE.MathUtils.degToRad(window.orientation);
    } else {
      screenOrientationAngle = 0;
    }
  }
  window.addEventListener('orientationchange', updateCinemaScreenOrientation);
  updateCinemaScreenOrientation();

  function setCinemaGyroQuaternion(quaternion, alpha, beta, gamma, headingObject) {
    gyroEuler.set(beta, alpha, -gamma, 'YXZ');
    quaternion.setFromEuler(gyroEuler);
    quaternion.multiply(gyroQ1);
    gyroQ0.setFromAxisAngle(gyroZAxis, -screenOrientationAngle);
    quaternion.multiply(gyroQ0);
    if (headingObject) {
      gyroForward.set(0, 0, -1).applyQuaternion(quaternion);
      headingObject.heading = Math.atan2(-gyroForward.x, -gyroForward.z);
    }
    gyroYawQuat.setFromAxisAngle(gyroYAxis, gyroYawOffset);
    quaternion.premultiply(gyroYawQuat);
  }

  function handleCinemaDeviceOrientation(event, fromNative = false) {
    if (!gyroEnabled || cameraMode === 'seat-picker' || (nativeGyroActive && !fromNative)) return;
    if (
      !Number.isFinite(event.alpha) ||
      !Number.isFinite(event.beta) ||
      !Number.isFinite(event.gamma)
    ) return;
    const now = performance.now();
    if (lastGyroEventTime && now - lastGyroEventTime < 10) return;
    lastGyroEventTime = now;
    const alpha = THREE.MathUtils.degToRad(event.alpha);
    const beta = THREE.MathUtils.degToRad(event.beta);
    const gamma = THREE.MathUtils.degToRad(event.gamma);

    if (!hasFilteredAngles) {
      filteredAlpha = alpha;
      filteredBeta = beta;
      filteredGamma = gamma;
      hasFilteredAngles = true;
    } else {
      filteredAlpha += shortestGyroAngleDelta(filteredAlpha, alpha) * 0.24;
      filteredBeta += shortestGyroAngleDelta(filteredBeta, beta) * 0.24;
      filteredGamma += shortestGyroAngleDelta(filteredGamma, gamma) * 0.24;
    }

    if (!gyroHasData || gyroNeedsRecenter) {
      const heading = { heading: 0 };
      setCinemaGyroQuaternion(
        targetGyroQuat,
        filteredAlpha,
        filteredBeta,
        filteredGamma,
        heading
      );
      gyroYawOffset = -heading.heading;
      targetGyroYawOffset = gyroYawOffset;
      if (!gyroHasData) {
        setCinemaGyroQuaternion(
          targetGyroQuat,
          filteredAlpha,
          filteredBeta,
          filteredGamma,
          null
        );
        smoothedGyroQuat.copy(targetGyroQuat);
        hasSmoothedGyroQuat = true;
        gyroHasData = true;
      }
      gyroNeedsRecenter = false;
    }
  }

  window.setCinemaGyroEnabled = async function (enabled) {
    const nextEnabled = Boolean(enabled);
    if (nextEnabled === gyroEnabled) return true;
    if (!nextEnabled) {
      gyroEnabled = false;
      nativeGyroActive = false;
      window.removeEventListener('deviceorientation', handleCinemaDeviceOrientation, true);
      window.removeEventListener('deviceorientationabsolute', handleCinemaDeviceOrientation, true);
      return false;
    }

    if (typeof DeviceOrientationEvent !== 'undefined' &&
        typeof DeviceOrientationEvent.requestPermission === 'function') {
      try {
        const permission = await DeviceOrientationEvent.requestPermission();
        if (permission !== 'granted') return false;
      } catch (error) {
        return false;
      }
    }

    gyroEnabled = true;
    nativeGyroActive = false;
    gyroHasData = false;
    hasFilteredAngles = false;
    hasSmoothedGyroQuat = false;
    gyroNeedsRecenter = true;
    updateCinemaScreenOrientation();
    window.addEventListener('deviceorientation', handleCinemaDeviceOrientation, true);
    window.addEventListener('deviceorientationabsolute', handleCinemaDeviceOrientation, true);
    return true;
  };

  window.setCinemaVrMode = async function (mode) {
    const nextMode = String(mode || 'GYRO').toUpperCase();
    let divider = document.getElementById('cardboard-divider');
    if (!divider) {
      divider = document.createElement('div');
      divider.id = 'cardboard-divider';
      divider.style.cssText =
        'position:fixed;top:0;bottom:0;left:50%;width:3px;z-index:30;' +
        'transform:translateX(-50%);pointer-events:none;' +
        'background:linear-gradient(to bottom,transparent,rgba(255,200,87,.9),transparent);';
      document.body.appendChild(divider);
    }

    if (nextMode === 'CARDBOARD') {
      divider.style.display = 'block';
      return window.setCinemaGyroEnabled(true);
    }

    divider.style.display = 'none';
    if (nextMode === 'HEADSET') {
      if (navigator.xr && typeof navigator.xr.requestSession === 'function') {
        try {
          const session = await navigator.xr.requestSession('immersive-vr', {
            optionalFeatures: ['local-floor', 'bounded-floor']
          });
          await renderer.xr.setSession(session);
        } catch (error) {}
      }
      return window.setCinemaGyroEnabled(true);
    }
    if (nextMode === 'OFF') return window.setCinemaGyroEnabled(false);
    return window.setCinemaGyroEnabled(true);
  };

  window.setCinemaNativeGyroAngles = function (alpha, beta, gamma) {
    if (!gyroEnabled) return false;
    const angles = [Number(alpha), Number(beta), Number(gamma)];
    if (!angles.every(Number.isFinite)) return false;
    if (!nativeGyroActive) {
      window.removeEventListener('deviceorientation', handleCinemaDeviceOrientation, true);
      window.removeEventListener('deviceorientationabsolute', handleCinemaDeviceOrientation, true);
      nativeGyroActive = true;
      gyroHasData = false;
      hasFilteredAngles = false;
      hasSmoothedGyroQuat = false;
      gyroNeedsRecenter = true;
    }
    handleCinemaDeviceOrientation({
      alpha:angles[0],
      beta:angles[1],
      gamma:angles[2]
    }, true);
    return gyroHasData;
  };

  window.focusCinemaScreen = function () {
    yaw = 0;
    pitch = 0;
    window.__cinemaGyroRoll = 0;
    gyroNeedsRecenter = true;
  };

  window.__cinemaZoomPercent = 100;
  window.adjustCinemaZoom = function (direction) {
    const zoomDirection = Math.sign(Number(direction) || 0);
    window.__cinemaZoomPercent = THREE.MathUtils.clamp(
      window.__cinemaZoomPercent + zoomDirection * 10,
      83,
      153
    );
    camera.fov = THREE.MathUtils.clamp(74 * 100 / window.__cinemaZoomPercent, 45, 90);
    camera.updateProjectionMatrix();
    return Math.round(window.__cinemaZoomPercent);
  };

  window.setCinemaCameraMode = function (mode) {
    const nextMode = mode === 'seat-picker' ? 'seat-picker' : 'seated';
    if (cameraMode === nextMode) return;
    cameraMode = nextMode;
    if (cameraMode === 'seat-picker') css3dLayer.classList.remove('iframe-interact');
    if (cameraMode === 'seated') {
      yaw = 0;
      pitch = 0;
      window.__cinemaGyroRoll = 0;
    }
  };

  window.dragCinemaView = function (deltaX, deltaY) {
    const dx = Number(deltaX) || 0;
    const dy = Number(deltaY) || 0;
    if (gyroEnabled && gyroHasData) {
      targetGyroYawOffset += dx * 0.0035;
    } else {
      yaw = THREE.MathUtils.clamp(yaw - dx / innerWidth * 2.4, -0.85, 0.85);
      pitch = THREE.MathUtils.clamp(pitch - dy / innerHeight * 1.4, -0.38, 0.38);
    }
  };

  function updateCamera() {
    if (!selectedSeat) return;
    if (cameraMode === 'seat-picker') {
      camera.position.set(0, 8.6, 13.5);
      camera.lookAt(0, 4.4, -5.5);
      return;
    }
    const direction = cameraTarget.clone().sub(selectedSeat.eyePos).normalize();
    direction.applyAxisAngle(new THREE.Vector3(0, 1, 0), yaw);
    const right = new THREE.Vector3().crossVectors(direction, new THREE.Vector3(0, 1, 0)).normalize();
    direction.applyAxisAngle(right, pitch);
    camera.position.copy(selectedSeat.eyePos);
    camera.lookAt(selectedSeat.eyePos.clone().add(direction.multiplyScalar(20)));
  }

  let pointerDownX = 0;
  let pointerDownY = 0;
  renderer.domElement.addEventListener('pointerdown', event => {
    dragging = true;
    lastX = event.clientX;
    lastY = event.clientY;
    pointerDownX = lastX;
    pointerDownY = lastY;
    renderer.domElement.setPointerCapture(event.pointerId);
  });
  renderer.domElement.addEventListener('pointermove', event => {
    if (!dragging) return;
    const dx = event.clientX - lastX;
    const dy = event.clientY - lastY;
    lastX = event.clientX;
    lastY = event.clientY;
    if (gyroEnabled && gyroHasData) {
      targetGyroYawOffset += dx * 0.0035;
    } else {
      yaw = THREE.MathUtils.clamp(yaw - dx / innerWidth * 2.4, -0.85, 0.85);
      pitch = THREE.MathUtils.clamp(pitch - dy / innerHeight * 1.4, -0.38, 0.38);
    }
  });
  function endDrag(event) {
    dragging = false;
    const moved = Math.hypot(event.clientX - pointerDownX, event.clientY - pointerDownY);
    if (moved < 8) {
      pointer.set(
        (event.clientX / innerWidth) * 2 - 1,
        -(event.clientY / innerHeight) * 2 + 1
      );
      raycaster.setFromCamera(pointer, camera);
      const hit = raycaster.intersectObjects(seatHitBoxes, false)[0];
      if (hit && hit.object.userData.seatId) {
        const seat = seatMap.get(hit.object.userData.seatId);
        if (seat) selectSeat(ROWS.indexOf(seat.rowName), seat.col);
      }
    }
  }
  renderer.domElement.addEventListener('pointerup', endDrag);
  renderer.domElement.addEventListener('pointercancel', () => { dragging = false; });

  const raycaster = new THREE.Raycaster();
  const pointer = new THREE.Vector2();
  const viewerPalette = [0x315b8e, 0x8e3f56, 0x3e806e, 0xa57937, 0x654b89, 0x357d91];
  const skinPalette = [0xe0ac8b, 0xf1c29b, 0xc68e6b, 0xe8b996, 0xd19874, 0xf0c4a0];

  function createPartyNameSprite(name, isHost) {
    const displayName = String(name || 'Penonton').slice(0, 24);
    const canvas = document.createElement('canvas');
    canvas.height = 96;
    const context = canvas.getContext('2d');
    context.font = 'bold 30px Arial, sans-serif';
    const textWidth = context.measureText(displayName).width;
    canvas.width = Math.min(420, Math.max(92, Math.ceil(textWidth + 48)));
    context.font = 'bold 30px Arial, sans-serif';
    context.fillStyle = isHost ? 'rgba(58,39,9,0.96)' : 'rgba(12,11,10,0.94)';
    context.strokeStyle = isHost ? '#ffd36e' : '#c69a4a';
    context.lineWidth = 3;
    const inset = 3;
    const radius = (canvas.height - inset * 2) / 2;
    context.beginPath();
    context.moveTo(inset + radius, inset);
    context.lineTo(canvas.width - inset - radius, inset);
    context.quadraticCurveTo(canvas.width - inset, inset, canvas.width - inset, inset + radius);
    context.lineTo(canvas.width - inset, canvas.height - inset - radius);
    context.quadraticCurveTo(
      canvas.width - inset,
      canvas.height - inset,
      canvas.width - inset - radius,
      canvas.height - inset
    );
    context.lineTo(inset + radius, canvas.height - inset);
    context.quadraticCurveTo(inset, canvas.height - inset, inset, canvas.height - inset - radius);
    context.lineTo(inset, inset + radius);
    context.quadraticCurveTo(inset, inset, inset + radius, inset);
    context.closePath();
    context.fill();
    context.stroke();
    const dotX = 20;
    const dotY = canvas.height / 2;
    context.beginPath();
    context.arc(dotX, dotY, 6, 0, Math.PI * 2);
    context.fillStyle = isHost ? '#ffd36e' : '#c69a4a';
    context.fill();
    context.fillStyle = isHost ? '#ffe4a1' : '#fff1d2';
    context.textAlign = 'left';
    context.textBaseline = 'middle';
    context.fillText(displayName, 33, dotY, canvas.width - 42);
    const texture = new THREE.CanvasTexture(canvas);
    texture.minFilter = THREE.LinearFilter;
    const sprite = new THREE.Sprite(new THREE.SpriteMaterial({
      map:texture, transparent:true, depthTest:false, depthWrite:false
    }));
    const badgeHeight = 0.28;
    sprite.scale.set(canvas.width / canvas.height * badgeHeight, badgeHeight, 1);
    sprite.position.set(0, 1.9, -0.02);
    sprite.renderOrder = 8;
    return sprite;
  }

  function createPartyViewer(viewer, seat) {
    const hash = Array.from(String(viewer.id || viewer.name || 'viewer'))
      .reduce((value, char) => (value * 31 + char.charCodeAt(0)) >>> 0, 7);
    const root = new THREE.Group();
    root.position.copy(seat.group.position);
    root.rotation.y = seat.group.rotation.y;
    const clothing = new THREE.MeshStandardMaterial({
      color:viewerPalette[hash % viewerPalette.length], roughness:0.72, metalness:0.08
    });
    const pants = new THREE.MeshStandardMaterial({
      color:[0x1e293b, 0x292524, 0x172554, 0x263238][(hash >>> 5) % 4],
      roughness:0.85
    });
    const skin = new THREE.MeshStandardMaterial({
      color:skinPalette[(hash >>> 3) % skinPalette.length], roughness:0.58
    });
    const hair = new THREE.MeshStandardMaterial({
      color:[0x18181b, 0x271914, 0x3f2a1d, 0x33231b][(hash >>> 7) % 4],
      roughness:0.8
    });
    const dark = new THREE.MeshStandardMaterial({
      color:0x111114, roughness:0.35, metalness:0.5
    });
    const accessory = (hash >>> 10) % 3;

    const thighGeometry = new THREE.CylinderGeometry(0.11, 0.1, 0.48, 12);
    thighGeometry.rotateX(Math.PI / 2);
    [-1, 1].forEach(side => {
      const thigh = new THREE.Mesh(thighGeometry, pants);
      thigh.position.set(side * 0.14, 0.56, -0.16);
      root.add(thigh);
      const shin = new THREE.Mesh(
        new THREE.CylinderGeometry(0.095, 0.085, 0.48, 12),
        pants
      );
      shin.position.set(side * 0.14, 0.32, -0.38);
      root.add(shin);
      const shoe = new THREE.Mesh(
        new THREE.SphereGeometry(0.1, 12, 10),
        dark
      );
      shoe.scale.set(0.8, 0.7, 1.45);
      shoe.position.set(side * 0.14, 0.12, -0.55);
      root.add(shoe);
    });

    const torsoGroup = new THREE.Group();
    torsoGroup.position.set(0, 0.62, 0.04);
    const chest = new THREE.Mesh(
      new THREE.CylinderGeometry(0.22, 0.24, 0.56, 16),
      clothing
    );
    chest.scale.set(1.18, 1, 0.82);
    chest.position.set(0, 0.28, 0);
    chest.rotation.x = -0.1;
    torsoGroup.add(chest);
    [-1, 1].forEach(side => {
      const shoulder = new THREE.Mesh(new THREE.SphereGeometry(0.115, 12, 12), clothing);
      shoulder.position.set(side * 0.28, 0.48, -0.02);
      torsoGroup.add(shoulder);
      const upperArm = new THREE.Mesh(
        new THREE.CylinderGeometry(0.075, 0.068, 0.34, 10),
        clothing
      );
      upperArm.position.set(side * 0.34, 0.31, -0.04);
      upperArm.rotation.z = side * -0.22;
      upperArm.rotation.x = -0.2;
      torsoGroup.add(upperArm);
      const forearm = new THREE.Mesh(
        new THREE.CylinderGeometry(0.062, 0.055, 0.32, 10),
        clothing
      );
      forearm.rotation.x = Math.PI / 2 - 0.15;
      forearm.position.set(side * 0.38, 0.16, -0.2);
      torsoGroup.add(forearm);
      const hand = new THREE.Mesh(new THREE.SphereGeometry(0.055, 10, 10), skin);
      hand.position.set(side * 0.38, 0.14, -0.35);
      torsoGroup.add(hand);
    });
    const collar = new THREE.Mesh(new THREE.TorusGeometry(0.155, 0.048, 10, 20), clothing);
    collar.rotation.x = Math.PI / 2 + 0.15;
    collar.position.set(0, 0.57, 0.02);
    torsoGroup.add(collar);

    const headGroup = new THREE.Group();
    headGroup.position.set(0, 0.76, -0.02);
    const neck = new THREE.Mesh(new THREE.CylinderGeometry(0.075, 0.085, 0.14, 12), skin);
    neck.position.set(0, -0.1, 0.01);
    headGroup.add(neck);
    const face = new THREE.Mesh(new THREE.SphereGeometry(0.165, 20, 20), skin);
    face.scale.set(0.95, 1.06, 1);
    headGroup.add(face);
    const hairCap = new THREE.Mesh(
      new THREE.SphereGeometry(0.172, 20, 16, 0, Math.PI * 2, 0, Math.PI * 0.62),
      hair
    );
    hairCap.rotation.x = 0.18;
    headGroup.add(hairCap);
    const eyeGeometry = new THREE.SphereGeometry(0.018, 8, 8);
    [-1, 1].forEach(side => {
      const eye = new THREE.Mesh(eyeGeometry, dark);
      eye.position.set(side * 0.055, 0.015, -0.152);
      headGroup.add(eye);
    });
    const mouth = new THREE.Mesh(
      new THREE.TorusGeometry(0.028, 0.005, 6, 12, Math.PI),
      dark
    );
    mouth.position.set(0, -0.055, -0.158);
    mouth.rotation.z = Math.PI;
    headGroup.add(mouth);

    if (accessory === 0) {
      const band = new THREE.Mesh(
        new THREE.TorusGeometry(0.185, 0.018, 8, 24, Math.PI),
        dark
      );
      band.position.set(0, 0.02, 0);
      headGroup.add(band);
      [-1, 1].forEach(side => {
        const cup = new THREE.Mesh(new THREE.CylinderGeometry(0.055, 0.055, 0.036, 14), dark);
        cup.rotation.z = Math.PI / 2;
        cup.position.set(side * 0.18, 0, 0);
        headGroup.add(cup);
      });
    } else if (accessory === 1) {
      const cap = new THREE.MeshStandardMaterial({ color:0x18181b, roughness:0.65 });
      const crown = new THREE.Mesh(
        new THREE.SphereGeometry(0.176, 18, 12, 0, Math.PI * 2, 0, Math.PI * 0.5),
        cap
      );
      crown.position.y = 0.02;
      headGroup.add(crown);
      const brim = new THREE.Mesh(
        new THREE.CylinderGeometry(0.16, 0.16, 0.015, 16, 1, false, -Math.PI * 0.35, Math.PI * 0.7),
        cap
      );
      brim.rotation.y = Math.PI;
      brim.position.set(0, 0.045, -0.1);
      headGroup.add(brim);
    }

    torsoGroup.add(headGroup);
    root.add(torsoGroup);
    const nameSprite = createPartyNameSprite(viewer.name, viewer.isHost === true);
    nameSprite.visible = partyViewerNamesVisible;
    root.add(nameSprite);
    partyViewersGroup.add(root);
    return {
      root, nameSprite, torsoGroup, headGroup,
      name:String(viewer.name || 'Penonton'),
      isHost:viewer.isHost === true,
      seatId:seat.id,
      phaseOffset:(hash % 628) / 100
    };
  }

  function disposePartyViewer(viewer) {
    partyViewersGroup.remove(viewer.root);
    viewer.root.traverse(object => {
      if (!object.isMesh && !object.isSprite) return;
      object.geometry?.dispose();
      const materials = Array.isArray(object.material) ? object.material : [object.material];
      materials.forEach(material => {
        material?.map?.dispose();
        material?.dispose();
      });
    });
  }

  window.setCinemaPartyViewers = function (viewers) {
    const nextViewers = Array.isArray(viewers) ? viewers : [];
    const activeIds = new Set(nextViewers.map(viewer => String(viewer.id || '')));
    partyViewerMap.forEach((current, id) => {
      if (!activeIds.has(id)) {
        disposePartyViewer(current);
        partyViewerMap.delete(id);
      }
    });
    nextViewers.forEach(viewer => {
      const id = String(viewer.id || '');
      const seatId = String(viewer.seat || '');
      const seat = seatMap.get(seatId);
      if (!id || !seat) return;
      const name = String(viewer.name || 'Penonton').slice(0, 24);
      const isHost = viewer.isHost === true;
      const current = partyViewerMap.get(id);
      if (!current) {
        partyViewerMap.set(id, createPartyViewer({ ...viewer, name, isHost }, seat));
        return;
      }
      if (current.seatId !== seatId) {
        current.root.position.copy(seat.group.position);
        current.root.rotation.y = seat.group.rotation.y;
        current.seatId = seatId;
      }
      if (current.name !== name || current.isHost !== isHost) {
        current.root.remove(current.nameSprite);
        current.nameSprite.material.map?.dispose();
        current.nameSprite.material.dispose();
        current.nameSprite = createPartyNameSprite(name, isHost);
        current.nameSprite.visible = partyViewerNamesVisible;
        current.root.add(current.nameSprite);
        current.name = name;
        current.isHost = isHost;
      }
    });
  };
  window.setCinemaPartyViewersVisible = function (visible) {
    partyViewerNamesVisible = Boolean(visible);
    window.__pendingCinemaViewerNamesVisible = partyViewerNamesVisible;
    partyViewerMap.forEach(viewer => {
      viewer.nameSprite.visible = partyViewerNamesVisible;
    });
  };
  const nameplateScreenPoint = new THREE.Vector3();
  const cinemaScreenLocalCorners = [
    new THREE.Vector3(-640, -310, 0),
    new THREE.Vector3(640, -310, 0),
    new THREE.Vector3(640, 310, 0),
    new THREE.Vector3(-640, 310, 0)
  ];
  const projectedCinemaScreenCorners = cinemaScreenLocalCorners.map(() => new THREE.Vector3());
  function updateProjectedCinemaScreenCorners() {
    cssScreenObject.updateMatrixWorld(true);
    camera.updateMatrixWorld();
    projectedCinemaScreenCorners.forEach((point, index) => {
      point.copy(cinemaScreenLocalCorners[index]);
      cssScreenObject.localToWorld(point).project(camera);
    });
  }
  function isNameplateOverCinemaScreen(nameSprite) {
    nameSprite.getWorldPosition(nameplateScreenPoint);
    nameplateScreenPoint.project(camera);
    if (
      nameplateScreenPoint.z < -1 ||
      nameplateScreenPoint.z > 1 ||
      Math.abs(nameplateScreenPoint.x) > 1 ||
      Math.abs(nameplateScreenPoint.y) > 1
    ) return false;
    let crossSign = 0;
    for (let i = 0; i < projectedCinemaScreenCorners.length; i++) {
      const start = projectedCinemaScreenCorners[i];
      const end = projectedCinemaScreenCorners[(i + 1) % projectedCinemaScreenCorners.length];
      const cross =
        (end.x - start.x) * (nameplateScreenPoint.y - start.y) -
        (end.y - start.y) * (nameplateScreenPoint.x - start.x);
      if (Math.abs(cross) < 0.0005) continue;
      const nextSign = Math.sign(cross);
      if (crossSign !== 0 && nextSign !== crossSign) return false;
      crossSign = nextSign;
    }
    return true;
  }
  window.setCinemaPartyViewers(window.__pendingCinemaPartyViewers);
  if (typeof window.__pendingCinemaViewerNamesVisible === 'boolean') {
    window.setCinemaPartyViewersVisible(window.__pendingCinemaViewerNamesVisible);
  }

  window.selectCinemaSeatAt = function (x, y) {
    pointer.set((Number(x) / innerWidth) * 2 - 1, -(Number(y) / innerHeight) * 2 + 1);
    raycaster.setFromCamera(pointer, camera);
    const hit = raycaster.intersectObjects(seatHitBoxes, false)[0];
    if (!hit || !hit.object.userData.seatId) return null;
    const seat = seatMap.get(hit.object.userData.seatId);
    if (!seat) return null;
    selectSeat(ROWS.indexOf(seat.rowName), seat.col);
    return seat.id;
  };
  selectSeat(4, 8);
  let lastRenderTime = 0;
  function animate() {
    requestAnimationFrame(animate);
    const time = performance.now();
    if (time - lastRenderTime < QUALITY.frameInterval) return;
    const frameDelta = Math.min((time - lastRenderTime) / 1000, 0.05);
    lastRenderTime = time;
    if (gyroEnabled && gyroHasData && hasFilteredAngles) {
      gyroYawOffset += shortestGyroAngleDelta(
        gyroYawOffset,
        targetGyroYawOffset
      ) * Math.min(1, frameDelta * 18);
      setCinemaGyroQuaternion(
        targetGyroQuat,
        filteredAlpha,
        filteredBeta,
        filteredGamma,
        null
      );
      if (!hasSmoothedGyroQuat) {
        smoothedGyroQuat.copy(targetGyroQuat);
        hasSmoothedGyroQuat = true;
      } else {
        smoothedGyroQuat.slerp(
          targetGyroQuat,
          1 - Math.exp(-12 * frameDelta)
        );
      }
      camera.position.copy(selectedSeat ? selectedSeat.eyePos : new THREE.Vector3(0, 3.35, 9.2));
      gyroForward.set(0, 0, -1).applyQuaternion(smoothedGyroQuat);
      camera.lookAt(gyroLookTarget.copy(camera.position).add(gyroForward));
    } else {
      updateCamera();
    }
    updateProjectedCinemaScreenCorners();
    partyViewerMap.forEach(viewer => {
      viewer.torsoGroup.position.y = 0.62 + Math.sin(time * 0.002 + viewer.phaseOffset) * 0.008;
      viewer.headGroup.rotation.y = Math.sin(time * 0.00075 + viewer.phaseOffset) * 0.07;
      viewer.headGroup.rotation.x = Math.cos(time * 0.00095 + viewer.phaseOffset) * 0.035;
      viewer.nameSprite.visible =
        partyViewerNamesVisible && !isNameplateOverCinemaScreen(viewer.nameSprite);
    });
    renderer.render(scene, camera);
    css3dRenderer.render(cssScene, camera);
  }
  animate();
  window.addEventListener('resize', () => {
    camera.aspect = innerWidth / innerHeight;
    camera.updateProjectionMatrix();
    renderer.setPixelRatio(Math.min(devicePixelRatio || 1, QUALITY.maxPixelRatio));
    renderer.setSize(innerWidth, innerHeight);
    css3dRenderer.setSize(innerWidth, innerHeight);
  });
})();
</script>
</body>
</html>
""".trimIndent()
}
