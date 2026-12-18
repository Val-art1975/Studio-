
(function () {
    "use strict";

    const THREE = window.THREE;
    if (!THREE || !window.scene) {
        console.error("VAL Character Engine: THREE або сцена не знайдені.");
        return;
    }

    const mat = {
        blue: new THREE.MeshStandardMaterial({ color: 0x159cff, roughness: 0.42 }),
        belly: new THREE.MeshStandardMaterial({ color: 0xffe7c4, roughness: 0.7 }),
        teal: new THREE.MeshStandardMaterial({ color: 0x18d8c5, roughness: 0.45, side: THREE.DoubleSide }),
        yellow: new THREE.MeshStandardMaterial({ color: 0xffd629, emissive: 0x8a5700, emissiveIntensity: 0.45, side: THREE.DoubleSide }),
        white: new THREE.MeshStandardMaterial({ color: 0xffffff }),
        pupil: new THREE.MeshStandardMaterial({ color: 0x142039 }),
        nostril: new THREE.MeshStandardMaterial({ color: 0x07528b })
    };

    function ellipsoid(parent, name, material, pos, size) {
        const mesh = new THREE.Mesh(new THREE.SphereGeometry(1, 32, 24), material);
        mesh.name = name;
        mesh.position.set(...pos);
        mesh.scale.set(...size);
        mesh.castShadow = true;
        mesh.receiveShadow = true;
        parent.add(mesh);
        return mesh;
    }

    function makeWing(parent, side) {
        const s = new THREE.Shape();
        s.moveTo(0, 0);
        s.quadraticCurveTo(0.34, 0.58, 0.98, 0.82);
        s.quadraticCurveTo(0.91, 0.43, 0.70, 0.20);
        s.quadraticCurveTo(0.88, 0.18, 0.91, -0.12);
        s.quadraticCurveTo(0.63, -0.04, 0.49, -0.34);
        s.quadraticCurveTo(0.27, -0.20, 0, 0);
        const wing = new THREE.Mesh(new THREE.ShapeGeometry(s, 20), mat.teal);
        wing.name = side < 0 ? "Left turquoise wing" : "Right turquoise wing";
        wing.position.set(side * 0.60, 1.72, -0.36);
        wing.rotation.y = side * -0.18;
        wing.scale.set(side, 1, 1);
        wing.castShadow = true;
        parent.add(wing);
    }

    function createPhil() {
        const previous = window.scene.getObjectByName("PHIL_CHARACTER");
        if (previous) {
            window.scene.remove(previous);
            previous.traverse(o => {
                if (o.geometry) o.geometry.dispose();
            });
        }

        const phil = new THREE.Group();
        phil.name = "PHIL_CHARACTER";

        // Тіло та кремове черевце
        ellipsoid(phil, "Bright blue body", mat.blue, [0, 1.12, 0], [0.72, 0.94, 0.58]);
        ellipsoid(phil, "Cream belly", mat.belly, [0, 1.10, 0.465], [0.49, 0.70, 0.17]);

        // Голова та мордочка
        ellipsoid(phil, "Phil head", mat.blue, [0, 2.24, 0.06], [0.86, 0.76, 0.70]);
        ellipsoid(phil, "Soft muzzle", mat.blue, [0, 2.00, 0.62], [0.43, 0.25, 0.28]);
        ellipsoid(phil, "Nose", mat.nostril, [0, 2.13, 0.86], [0.095, 0.065, 0.045]);

        // Великі очі
        [-1, 1].forEach(side => {
            const x = side * 0.32;
            ellipsoid(phil, "Eye white " + side, mat.white, [x, 2.34, 0.66], [0.235, 0.285, 0.13]);
            ellipsoid(phil, "Eye pupil " + side, mat.pupil, [x + 0.045, 2.33, 0.775], [0.105, 0.155, 0.055]);
            ellipsoid(phil, "Eye sparkle " + side, mat.white, [x + 0.075, 2.405, 0.82], [0.042, 0.052, 0.025]);
        });

        // Жовта зірочка на чолі
        const starShape = new THREE.Shape();
        for (let i = 0; i < 10; i++) {
            const a = Math.PI / 2 + i * Math.PI / 5;
            const r = i % 2 === 0 ? 0.17 : 0.075;
            const x = Math.cos(a) * r;
            const y = Math.sin(a) * r;
            if (i === 0) starShape.moveTo(x, y);
            else starShape.lineTo(x, y);
        }
        starShape.closePath();
        const star = new THREE.Mesh(new THREE.ShapeGeometry(starShape), mat.yellow);
        star.name = "Yellow star on forehead";
        star.position.set(0, 2.78, 0.625);
        phil.add(star);

        // Бірюзовий гребінь
        for (let i = 0; i < 4; i++) {
            const crest = new THREE.Mesh(new THREE.ConeGeometry(0.12, 0.30, 20), mat.teal);
            crest.name = "Turquoise crest " + i;
            crest.position.set(0, 2.89, 0.25 - i * 0.22);
            phil.add(crest);
        }

        // Бірюзові крила
        makeWing(phil, -1);
        makeWing(phil, 1);

        // Ручки та ніжки
        [-1, 1].forEach(side => {
            const arm = ellipsoid(phil, "Arm " + side, mat.blue, [side * 0.72, 1.36, 0.13], [0.19, 0.42, 0.20]);
            arm.rotation.z = side * -0.28;
            ellipsoid(phil, "Foot " + side, mat.blue, [side * 0.39, 0.27, 0.18], [0.32, 0.25, 0.40]);
        });

        // Вигнутий хвіст
        const tailCurve = new THREE.CatmullRomCurve3([
            new THREE.Vector3(0, 0.86, -0.38),
            new THREE.Vector3(0.02, 0.72, -0.78),
            new THREE.Vector3(0.12, 0.53, -1.10),
            new THREE.Vector3(0.24, 0.48, -1.38)
        ]);
        const tail = new THREE.Mesh(new THREE.TubeGeometry(tailCurve, 32, 0.105, 12, false), mat.blue);
        tail.name = "Curved blue tail";
        phil.add(tail);

        // Жовтий півмісяць на кінчику хвоста
        const moonShape = new THREE.Shape();
        moonShape.absarc(0, 0, 0.23, -Math.PI / 2, Math.PI / 2, false);
        moonShape.absarc(0.105, 0, 0.19, Math.PI / 2, -Math.PI / 2, true);
        moonShape.closePath();
        const moon = new THREE.Mesh(new THREE.ShapeGeometry(moonShape, 32), mat.yellow);
        moon.name = "Glowing yellow crescent moon";
        moon.position.set(0.24, 0.48, -1.43);
        phil.add(moon);

        window.scene.add(phil);
        if (window.camera) {
            window.camera.position.set(4.2, 3.4, 7.2);
            window.camera.lookAt(0, 1.55, 0);
        }
        return phil;
    }

    window.VAL_CHARACTER_ENGINE = {
        createPhil: createPhil,
        version: "1.1.0"
    };

    console.log("VAL Character Engine 1.1.0 готовий.");
})();
