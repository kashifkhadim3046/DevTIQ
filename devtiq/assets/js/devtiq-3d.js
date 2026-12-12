(function () {
  const canvas = document.getElementById('three-globe-canvas');
  if (canvas) {
    let webglReady = false;
    try {
      if (window.THREE) {
        const renderer = new THREE.WebGLRenderer({ canvas, alpha: true, antialias: true });
        renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2));
        const scene = new THREE.Scene();
        const camera = new THREE.PerspectiveCamera(45, canvas.clientWidth / (canvas.clientHeight || 1), 0.1, 100);
        camera.position.z = 4.2;

        const resize = () => {
          const w = canvas.clientWidth || 320;
          const h = canvas.clientHeight || 320;
          renderer.setSize(w, h, false);
          camera.aspect = w / h;
          camera.updateProjectionMatrix();
        };
        resize();
        window.addEventListener('resize', resize);

        const globeGeom = new THREE.IcosahedronGeometry(1.35, 2);
        const wireMat = new THREE.MeshBasicMaterial({ color: 0x38bdf8, wireframe: true, transparent: true, opacity: 0.45 });
        const globe = new THREE.Mesh(globeGeom, wireMat);
        scene.add(globe);

        const ringGeom = new THREE.TorusGeometry(1.78, 0.015, 8, 72);
        const ringMat = new THREE.MeshBasicMaterial({ color: 0x00e5ff, transparent: true, opacity: 0.55 });
        const ring = new THREE.Mesh(ringGeom, ringMat);
        ring.rotation.x = 1.15;
        scene.add(ring);

        const partCount = 180;
        const pos = new Float32Array(partCount * 3);
        for (let i = 0; i < partCount * 3; i++) {
          pos[i] = (Math.random() - 0.5) * 6.5;
        }
        const pGeom = new THREE.BufferGeometry();
        pGeom.setAttribute('position', new THREE.BufferAttribute(pos, 3));
        const pMat = new THREE.PointsMaterial({ color: 0x7dd3fc, size: 0.04, transparent: true, opacity: 0.8 });
        const particles = new THREE.Points(pGeom, pMat);
        scene.add(particles);

        const animate = () => {
          requestAnimationFrame(animate);
          globe.rotation.y += 0.004;
          globe.rotation.x += 0.0012;
          ring.rotation.z -= 0.003;
          particles.rotation.y -= 0.001;
          renderer.render(scene, camera);
        };
        animate();
        webglReady = true;
      }
    } catch (_) {
      webglReady = false;
    }

    // Graceful 2D fallback if WebGL / Three.js unavailable
    if (!webglReady) {
      const ctx = canvas.getContext('2d');
      if (ctx) {
        let t = 0;
        const drawFallback = () => {
          const w = canvas.width = canvas.clientWidth || 360;
          const h = canvas.height = canvas.clientHeight || 360;
          ctx.clearRect(0, 0, w, h);
          const cx = w / 2, cy = h / 2, r = Math.min(w, h) * 0.32;
          ctx.strokeStyle = 'rgba(56, 189, 248, 0.55)';
          ctx.lineWidth = 1.5;
          ctx.beginPath();
          ctx.arc(cx, cy, r, 0, Math.PI * 2);
          ctx.stroke();
          for (let i = 0; i < 14; i++) {
            const a = t + (i * Math.PI * 2) / 14;
            const x = cx + Math.cos(a) * r;
            const y = cy + Math.sin(a * 0.5) * r * 0.5;
            ctx.fillStyle = '#00e5ff';
            ctx.beginPath();
            ctx.arc(x, y, 3, 0, Math.PI * 2);
            ctx.fill();
          }
          t += 0.015;
          requestAnimationFrame(drawFallback);
        };
        drawFallback();
      }
    }
  }

  if (window.gsap) {
    gsap.from('.glass-card', {
      y: 22,
      opacity: 0,
      duration: 0.65,
      stagger: 0.08,
      ease: 'power2.out'
    });
  }
})();
