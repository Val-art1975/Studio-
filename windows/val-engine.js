(function () {
  function startVAL() {
    if (!window.THREE || !window.scene) {
      setTimeout(startVAL, 1000);
      return;
    }

    const T = window.THREE;
    let selected = null;

    const panel = document.createElement("div");
    panel.style.cssText =
      "background:#182536;color:white;padding:12px;margin:10px;border-radius:10px";

    panel.innerHTML = `
      <h3>VAL PRO ENGINE</h3>
      <button id="valDuplicate">Копіювати модель</button>
      <button id="valCenter">Центрувати</button>
      <button id="valGroup">Об'єднати</button>
      <button id="valDelete">Видалити</button>
      <button id="valSave">Зберегти GLB</button>
      <button id="valOpen">Відкрити GLB</button>
      <p id="valStatus">VAL Engine готовий</p>
      <input id="valFile" type="file" accept=".glb,.gltf" hidden>
    `;

    const target = document.querySelector(".panel") || document.body;
    target.appendChild(panel);

    const status = (s) =>
      document.getElementById("valStatus").textContent = s;

    function pick(e) {
      const rect = e.target.getBoundingClientRect();
      const mouse = new T.Vector2(
        ((e.clientX - rect.left) / rect.width) * 2 - 1,
        -((e.clientY - rect.top) / rect.height) * 2 + 1
      );
      const camera = window.camera;
      if (!camera) return;
      const ray = new T.Raycaster();
      ray.setFromCamera(mouse, camera);
      const objects = [];
      scene.traverse(o => {
        if (o.isMesh) objects.push(o);
      });
      const hits = ray.intersectObjects(objects, false);
      if (hits.length) {
        selected = hits[0].object;
        status("Вибрано: " + selected.name);
      }
    }

    const canvas = document.querySelector("canvas");
    if (canvas) canvas.addEventListener("dblclick", pick);

    document.getElementById("valDuplicate").onclick = () => {
      if (!selected) return status("Спочатку вибери модель");
      const copy = selected.clone(true);
      copy.position.x += 1;
      scene.add(copy);
      selected = copy;
      status("Модель скопійовано");
    };

    document.getElementById("valCenter").onclick = () => {
      if (!selected) return status("Спочатку вибери модель");
      const box = new T.Box3().setFromObject(selected);
      const center = box.getCenter(new T.Vector3());
      selected.position.sub(center);
      status("Модель відцентровано");
    };

    document.getElementById("valGroup").onclick = () => {
      const group = new T.Group();
      const items = [];
      scene.children.forEach(o => {
        if (o.isMesh) items.push(o);
      });
      if (items.length < 2) return status("Потрібно дві або більше частин");
      items.forEach(o => group.attach(o));
      scene.add(group);
      selected = group;
      status("Частини об'єднано");
    };

    document.getElementById("valDelete").onclick = () => {
      if (!selected) return status("Спочатку вибери модель");
      scene.remove(selected);
      selected = null;
      status("Модель видалено");
    };

    document.getElementById("valSave").onclick = () => {
      if (!window.THREE.GLTFExporter)
        return status("GLTFExporter не підключено");
      const exporter = new T.GLTFExporter();
      exporter.parse(scene, result => {
        const blob = new Blob([result], {type:"model/gltf-binary"});
        const url = URL.createObjectURL(blob);
        const a = document.createElement("a");
        a.href = url;
        a.download = "VAL-project.glb";
        a.click();
        URL.revokeObjectURL(url);
        status("Проєкт збережено");
      }, {binary:true});
    };

    document.getElementById("valOpen").onclick = () =>
      document.getElementById("valFile").click();

    document.getElementById("valFile").onchange = e => {
      const file = e.target.files[0];
      if (!file) return;
      const loader = new T.GLTFLoader();
      loader.load(URL.createObjectURL(file), gltf => {
        scene.add(gltf.scene);
        selected = gltf.scene;
        status("Модель завантажено");
      }, undefined, () => status("Помилка завантаження"));
    };
  }

  startVAL();
})();
