(() => {
    const canvas = document.querySelector("canvas[data-hero-3d]");
    const hero = document.getElementById("hero");
    if (!canvas || !hero) return;

    const reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
    const smallScreen = window.matchMedia("(max-width: 640px)").matches;
    if (reducedMotion || smallScreen) return;

    const gl = canvas.getContext("webgl", {
        alpha: true,
        antialias: true,
        depth: false,
        premultipliedAlpha: true,
        powerPreference: "low-power"
    }) || canvas.getContext("experimental-webgl", { alpha: true, antialias: true });
    if (!gl) return;

    function compileShader(type, source) {
        const shader = gl.createShader(type);
        if (!shader) return null;
        gl.shaderSource(shader, source);
        gl.compileShader(shader);
        if (!gl.getShaderParameter(shader, gl.COMPILE_STATUS)) {
            gl.deleteShader(shader);
            return null;
        }
        return shader;
    }

    function createProgram(vsSource, fsSource) {
        const vs = compileShader(gl.VERTEX_SHADER, vsSource);
        const fs = compileShader(gl.FRAGMENT_SHADER, fsSource);
        if (!vs || !fs) return null;
        const program = gl.createProgram();
        gl.attachShader(program, vs);
        gl.attachShader(program, fs);
        gl.linkProgram(program);
        gl.deleteShader(vs);
        gl.deleteShader(fs);
        if (!gl.getProgramParameter(program, gl.LINK_STATUS)) {
            gl.deleteProgram(program);
            return null;
        }
        return program;
    }

    // 1. Soft 3D silk contour ribbons evoking Lục Ngạn terraced fruit hills & lake mist
    const ribbonProgram = createProgram(
        `
        attribute vec3 aPosition;
        attribute vec2 aMeta;
        uniform mat4 uProjection;
        uniform mat4 uModelView;
        varying float vRatio;
        varying float vAcross;
        void main() {
            vRatio = aMeta.x;
            vAcross = aMeta.y;
            gl_Position = uProjection * uModelView * vec4(aPosition, 1.0);
        }
        `,
        `
        precision mediump float;
        uniform vec3 uColor;
        uniform float uOpacity;
        varying float vRatio;
        varying float vAcross;
        void main() {
            float edgeFade = smoothstep(0.0, 0.92, 1.0 - abs(vAcross));
            float endFade = smoothstep(0.0, 0.16, vRatio) * smoothstep(1.0, 0.84, vRatio);
            float alpha = edgeFade * endFade * uOpacity;
            gl_FragColor = vec4(uColor * alpha, alpha);
        }
        `
    );

    // 2. Soft sunlit orchard bokeh motes drifting calmly in 3D space
    const moteProgram = createProgram(
        `
        attribute vec3 aPosition;
        attribute float aScale;
        uniform mat4 uProjection;
        uniform mat4 uModelView;
        uniform float uPixelRatio;
        varying float vDepth;
        void main() {
            vec4 mvPos = uModelView * vec4(aPosition, 1.0);
            float dist = max(1.5, -mvPos.z);
            vDepth = clamp(1.0 - (dist - 8.0) / 14.0, 0.25, 1.0);
            gl_PointSize = clamp((135.0 * aScale * uPixelRatio) / dist, 2.5, 28.0);
            gl_Position = uProjection * mvPos;
        }
        `,
        `
        precision mediump float;
        varying float vDepth;
        void main() {
            vec2 delta = gl_PointCoord - vec2(0.5);
            float d = length(delta) * 2.0;
            if (d > 1.0) discard;
            float glow = pow(1.0 - d, 2.2);
            vec3 coreColor = mix(vec3(0.91, 0.81, 0.59), vec3(1.0, 0.97, 0.88), glow);
            float alpha = glow * 0.44 * vDepth;
            gl_FragColor = vec4(coreColor * alpha, alpha);
        }
        `
    );

    if (!ribbonProgram || !moteProgram) return;

    function createPerspective(fovRad, aspect, near, far) {
        const f = 1.0 / Math.tan(fovRad * 0.5);
        const nf = 1.0 / (near - far);
        return new Float32Array([
            f / aspect, 0, 0, 0,
            0, f, 0, 0,
            0, 0, (far + near) * nf, -1,
            0, 0, (2 * far * near) * nf, 0
        ]);
    }

    function buildModelView(rotX, rotY, camY, camZ) {
        const cx = Math.cos(rotX);
        const sx = Math.sin(rotX);
        const cy = Math.cos(rotY);
        const sy = Math.sin(rotY);
        return new Float32Array([
            cy, sy * sx, -sy * cx, 0,
            0, cx, sx, 0,
            sy, -cy * sx, cy * cx, 0,
            0, -camY, -camZ, 1
        ]);
    }

    const ribbonConfigs = [
        { y: -1.75, z: -2.0, width: 0.16, color: [0.49, 0.70, 0.53], opacity: 0.26, amp: 0.54, freq: 0.42, speed: 0.25, phase: 0.0 },
        { y: -0.92, z: -3.3, width: 0.20, color: [0.85, 0.72, 0.46], opacity: 0.22, amp: 0.66, freq: 0.34, speed: 0.20, phase: 1.4 },
        { y: -0.05, z: -4.7, width: 0.22, color: [0.85, 0.56, 0.49], opacity: 0.18, amp: 0.48, freq: 0.30, speed: 0.16, phase: 2.8 },
        { y: 0.88, z: -6.0, width: 0.26, color: [0.55, 0.73, 0.60], opacity: 0.16, amp: 0.60, freq: 0.26, speed: 0.13, phase: 4.1 }
    ];

    const SEGMENTS = 68;
    const SPAN = 22.5;
    const VERTS_PER_RIBBON = (SEGMENTS + 1) * 2;

    const ribbonMeta = new Float32Array(VERTS_PER_RIBBON * 2);
    for (let i = 0; i <= SEGMENTS; i++) {
        const ratio = i / SEGMENTS;
        const base = i * 4;
        ribbonMeta[base] = ratio;
        ribbonMeta[base + 1] = -1.0;
        ribbonMeta[base + 2] = ratio;
        ribbonMeta[base + 3] = 1.0;
    }
    const ribbonMetaBuffer = gl.createBuffer();
    gl.bindBuffer(gl.ARRAY_BUFFER, ribbonMetaBuffer);
    gl.bufferData(gl.ARRAY_BUFFER, ribbonMeta, gl.STATIC_DRAW);

    const ribbons = ribbonConfigs.map(cfg => {
        const positions = new Float32Array(VERTS_PER_RIBBON * 3);
        const buffer = gl.createBuffer();
        gl.bindBuffer(gl.ARRAY_BUFFER, buffer);
        gl.bufferData(gl.ARRAY_BUFFER, positions, gl.DYNAMIC_DRAW);
        return { cfg, positions, buffer };
    });

    const MOTE_COUNT = 68;
    const baseMotes = [];
    const motePositions = new Float32Array(MOTE_COUNT * 3);
    const moteScales = new Float32Array(MOTE_COUNT);
    for (let i = 0; i < MOTE_COUNT; i++) {
        const x = (Math.random() - 0.5) * 16.5;
        const y = (Math.random() - 0.5) * 8.2;
        const z = -1.4 - Math.random() * 6.5;
        baseMotes.push({
            x, y, z,
            driftX: 0.14 + Math.random() * 0.24,
            driftY: 0.11 + Math.random() * 0.20,
            phase: Math.random() * Math.PI * 2
        });
        motePositions[i * 3] = x;
        motePositions[i * 3 + 1] = y;
        motePositions[i * 3 + 2] = z;
        moteScales[i] = 0.65 + Math.random() * 0.95;
    }

    const motePosBuffer = gl.createBuffer();
    gl.bindBuffer(gl.ARRAY_BUFFER, motePosBuffer);
    gl.bufferData(gl.ARRAY_BUFFER, motePositions, gl.DYNAMIC_DRAW);

    const moteScaleBuffer = gl.createBuffer();
    gl.bindBuffer(gl.ARRAY_BUFFER, moteScaleBuffer);
    gl.bufferData(gl.ARRAY_BUFFER, moteScales, gl.STATIC_DRAW);

    const rLoc = {
        pos: gl.getAttribLocation(ribbonProgram, "aPosition"),
        meta: gl.getAttribLocation(ribbonProgram, "aMeta"),
        proj: gl.getUniformLocation(ribbonProgram, "uProjection"),
        mv: gl.getUniformLocation(ribbonProgram, "uModelView"),
        color: gl.getUniformLocation(ribbonProgram, "uColor"),
        opacity: gl.getUniformLocation(ribbonProgram, "uOpacity")
    };

    const mLoc = {
        pos: gl.getAttribLocation(moteProgram, "aPosition"),
        scale: gl.getAttribLocation(moteProgram, "aScale"),
        proj: gl.getUniformLocation(moteProgram, "uProjection"),
        mv: gl.getUniformLocation(moteProgram, "uModelView"),
        dpr: gl.getUniformLocation(moteProgram, "uPixelRatio")
    };

    let projection = createPerspective(44 * Math.PI / 180, 1.6, 0.1, 100);
    let dpr = Math.min(window.devicePixelRatio || 1, 1.75);
    let contextLost = false;

    function resize() {
        if (contextLost) return;
        const rect = hero.getBoundingClientRect();
        dpr = Math.min(window.devicePixelRatio || 1, 1.75);
        const w = Math.max(1, Math.floor(rect.width * dpr));
        const h = Math.max(1, Math.floor(rect.height * dpr));
        if (canvas.width !== w || canvas.height !== h) {
            canvas.width = w;
            canvas.height = h;
        }
        gl.viewport(0, 0, w, h);
        projection = createPerspective(44 * Math.PI / 180, w / Math.max(1, h), 0.1, 100);
    }
    resize();

    let resizeTimer = null;
    window.addEventListener("resize", () => {
        clearTimeout(resizeTimer);
        resizeTimer = setTimeout(resize, 120);
    }, { passive: true });

    canvas.addEventListener("webglcontextlost", event => {
        event.preventDefault();
        contextLost = true;
    });

    const pointer = { x: 0, y: 0 };
    const smooth = { x: 0, y: 0 };
    hero.addEventListener("pointermove", event => {
        if (event.pointerType === "touch") return;
        const rect = hero.getBoundingClientRect();
        pointer.x = ((event.clientX - rect.left) / Math.max(1, rect.width)) * 2 - 1;
        pointer.y = ((event.clientY - rect.top) / Math.max(1, rect.height)) * 2 - 1;
    }, { passive: true });
    hero.addEventListener("pointerleave", () => {
        pointer.x = 0;
        pointer.y = 0;
    });

    let heroInView = true;
    if ("IntersectionObserver" in window) {
        const obs = new IntersectionObserver(entries => {
            if (entries[0]) heroInView = entries[0].isIntersecting;
        }, { threshold: 0.02 });
        obs.observe(hero);
    }

    gl.enable(gl.BLEND);
    gl.clearColor(0, 0, 0, 0);

    const startTime = performance.now();
    canvas.classList.add("is-ready");

    function animate(now) {
        requestAnimationFrame(animate);
        if (!heroInView || document.hidden || contextLost) return;

        const t = (now - startTime) * 0.001;
        smooth.x += (pointer.x - smooth.x) * 0.035;
        smooth.y += (pointer.y - smooth.y) * 0.035;

        const modelView = buildModelView(-smooth.y * 0.045, smooth.x * 0.085, 0.55, 10.5);
        gl.clear(gl.COLOR_BUFFER_BIT);

        // Draw layered 3D hill contour ribbons
        gl.useProgram(ribbonProgram);
        gl.blendFunc(gl.ONE, gl.ONE_MINUS_SRC_ALPHA);
        gl.uniformMatrix4fv(rLoc.proj, false, projection);
        gl.uniformMatrix4fv(rLoc.mv, false, modelView);

        gl.bindBuffer(gl.ARRAY_BUFFER, ribbonMetaBuffer);
        gl.enableVertexAttribArray(rLoc.meta);
        gl.vertexAttribPointer(rLoc.meta, 2, gl.FLOAT, false, 0, 0);

        for (const ribbon of ribbons) {
            const { cfg, positions, buffer } = ribbon;
            for (let i = 0; i <= SEGMENTS; i++) {
                const ratio = i / SEGMENTS;
                const x = (ratio - 0.5) * SPAN;
                const y = cfg.y
                    + Math.sin(x * cfg.freq + t * cfg.speed + cfg.phase) * cfg.amp
                    + Math.cos(x * (cfg.freq * 0.55) - t * (cfg.speed * 0.7) + cfg.phase) * (cfg.amp * 0.35);
                const z = cfg.z + Math.sin(ratio * Math.PI + t * 0.16) * 0.45;
                const halfW = cfg.width * 0.5;
                const base = i * 6;
                positions[base] = x;
                positions[base + 1] = y - halfW;
                positions[base + 2] = z;
                positions[base + 3] = x;
                positions[base + 4] = y + halfW;
                positions[base + 5] = z;
            }
            gl.bindBuffer(gl.ARRAY_BUFFER, buffer);
            gl.bufferSubData(gl.ARRAY_BUFFER, 0, positions);
            gl.enableVertexAttribArray(rLoc.pos);
            gl.vertexAttribPointer(rLoc.pos, 3, gl.FLOAT, false, 0, 0);
            gl.uniform3fv(rLoc.color, cfg.color);
            gl.uniform1f(rLoc.opacity, cfg.opacity);
            gl.drawArrays(gl.TRIANGLE_STRIP, 0, VERTS_PER_RIBBON);
        }

        // Draw 3D sunlit orchard bokeh motes
        gl.useProgram(moteProgram);
        gl.blendFunc(gl.ONE, gl.ONE);
        gl.uniformMatrix4fv(mLoc.proj, false, projection);
        gl.uniformMatrix4fv(mLoc.mv, false, modelView);
        gl.uniform1f(mLoc.dpr, dpr);

        for (let i = 0; i < MOTE_COUNT; i++) {
            const m = baseMotes[i];
            motePositions[i * 3] = m.x + Math.sin(t * m.driftX + m.phase) * 0.55;
            motePositions[i * 3 + 1] = m.y + Math.cos(t * m.driftY + m.phase) * 0.45;
            motePositions[i * 3 + 2] = m.z;
        }
        gl.bindBuffer(gl.ARRAY_BUFFER, motePosBuffer);
        gl.bufferSubData(gl.ARRAY_BUFFER, 0, motePositions);
        gl.enableVertexAttribArray(mLoc.pos);
        gl.vertexAttribPointer(mLoc.pos, 3, gl.FLOAT, false, 0, 0);

        gl.bindBuffer(gl.ARRAY_BUFFER, moteScaleBuffer);
        gl.enableVertexAttribArray(mLoc.scale);
        gl.vertexAttribPointer(mLoc.scale, 1, gl.FLOAT, false, 0, 0);

        gl.drawArrays(gl.POINTS, 0, MOTE_COUNT);
    }

    requestAnimationFrame(animate);
})();
