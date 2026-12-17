
(function () {
    "use strict";

    const THREE = window.THREE;

    if (!THREE || !window.scene) {
        console.error("VAL Character Engine: THREE або сцена не знайдені.");
        return;
    }

    const materials = {
        blue: new THREE.MeshStandardMaterial({ color: 0x168cff, roughness: 0.48 }),
        belly: new THREE.MeshStandardMaterial({ color: 0xffe4b8, roughness: 0.65 }),
        teal: new THREE.MeshStandardMaterial({ color: 0x16d5c2, roughness: 0.5 }),
        yellow: new THREE.MeshStandardMaterial({ color: 0xffd928, roughness: 0.4 }),
        dark: new THREE.MeshStandardMaterial({ color: 0x17213d }),
        white: new THREE.MeshStandardMaterial({ color: 0xffffff }),
        black: new THREE.MeshStandardMaterial({ color: 0x101522 })
    };

    function sphere(parent, name, material, position, scale, detail = 32) {
        const geometry = new THREE.SphereGeometry(1, detail, detail);
        const mesh = new THREE.Mesh(geometry, material);
        mesh.name = name;
        mesh.position.set(...position);
        mesh.scale.set(...scale);
        parent.add(mesh);
        return mesh;
    }

    function cone(parent, name, material, position, radius, height, rotation) {
        const mesh = new THREE.Mesh(
            new THREE.ConeGeometry(radius, height, 24),
            material
        );
        mesh.name = name;
        mesh.position.set(...position);
        mesh.rotation.set(...rotation);
        parent.add(mesh);
        return mesh;
    }

    function createPhil() {
        const old = window.scene.getObjectByName("PHIL_CHARACTER");
        if (old) window.scene.remove(old);

        const phil = new THREE.Group();
        phil.name = "PHIL_CHARACTER";

        // Тіло та животик
        sphere(phil, "Blue body", materials.blue, [0, 1.15, 0], [0.78, 1.05, 0.58]);
        sphere(phil, "Cream belly", materials.belly, [0, 1.12, 0.48], [0.53, 0.78, 0.18]);

        // Голова
        sphere(phil, "Dragon head", materials.blue, [0, 2.35, 0.05], [0.88, 0.76, 0.72]);

        // Очі
        sphere(phil, "Left eye", materials.white, [-0.34, 2.45, 0.67], [0.24, 0.29, 0.13]);
        sphere(phil, "Right eye", materials.white, [0.34, 2.45, 0.67], [0.24, 0.29, 0.13]);
        sphere(phil, "Left pupil", materials.black, [-0.30, 2.43, 0.79], [0.105, 0.15, 0.07]);
        sphere(phil, "Right pupil", materials.black, [0.38, 2.43, 0.79], [0.105, 0.15, 0.07]);

        // Мордочка
        sphere(phil, "Muzzle", materials.blue, [0, 2.13, 0.65], [0.43, 0.25, 0.32]);
        sphere(phil, "Nose", materials.dark, [0, 2.22, 0.91], [0.10, 0.07, 0.06]);

        // Зірочка на лобі
        const starShape = new THREE.Shape();
        for (let i = 0; i < 10; i++) {
            const angle = Math.PI / 2 + i * Math.PI / 5;
            const radius = i % 2 === 0 ? 0.19 : 0.085;
            const x = Math.cos(angle) * radius;
            const y = Math.sin(angle) * radius;
            if (i === 0) starShape.moveTo(x, y);
            else starShape.lineTo(x, y);
        }
        starShape.closePath();

        const star = new THREE.Mesh(
            new THREE.ShapeGeometry(starShape),
            materials.yellow
        );
        star.name = "Yellow forehead star";
        star.position.set(0, 2.91, 0.55);
        phil.add(star);

        // Бірюзовий гребінь
        for (let i = 0; i < 3; i++) {
            cone(
                phil, "Teal crest " + i, materials.teal,
                [0, 3.05 + i * 0.02, -0.12 - i * 0.28],
                0.16, 0.38, [0, 0, 0]
            );
        }

        // Крила
        sphere(phil, "Left wing", materials.teal, [-1.05, 1.75, -0.12], [0.22, 0.78, 0.12]);
        sphere(phil, "Right wing", materials.teal, [1.05, 1.75, -0.12], [0.22, 0.78, 0.12]);

        // Руки
        sphere(phil, "Left arm", materials.blue, [-0.78, 1.48, 0.12], [0.20, 0.48, 0.22]);
        sphere(phil, "Right arm", materials.blue, [0.78, 1.48, 0.12], [0.20, 0.48, 0.22]);

        // Ноги
        sphere(phil, "Left foot", materials.blue, [-0.42, 0.25, 0.12], [0.34, 0.28, 0.42]);
        sphere(phil, "Right foot", materials.blue, [0.42, 0.25, 0.12], [0.34, 0.28, 0.42]);

        // Хвіст
        const tail = new THREE.Mesh(
            new THREE.CylinderGeometry(0.10, 0.28, 1.15, 24),
            materials.blue
        );
        tail.name = "Dragon tail";
        tail.position.set(0, 0.85, -0.85);
        tail.rotation.x = -1.0;
        phil.add(tail);

        // Місяць на кінчику хвоста
        const moonOuter = new THREE.Mesh(
            new THREE.TorusGeometry(0.22, 0.075, 12, 32, Math.PI * 1.65),
            materials.yellow
        );
        moonOuter.name = "Glowing yellow crescent";
        moonOuter.position.set(0, 0.15, -1.42);
        moonOuter.rotation.x = Math.PI / 2;
        phil.add(moonOuter);

        window.scene.add(phil);
        phil.position.set(0, 0, 0);

        if (window.camera) {
            window.camera.position.set(4.5, 3.8, 7);
            window.camera.lookAt(0, 1.5, 0);
        }

        return phil;
    }

    window.VAL_CHARACTER_ENGINE = {
        createPhil,
        version: "1.0.0"
    };

    console.log("VAL Character Engine готовий.");
})();
