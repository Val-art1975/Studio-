
const { contextBridge, ipcRenderer } = require('electron');

contextBridge.exposeInMainWorld('valAI', {
    selectImage: () => ipcRenderer.invoke('val:select-image'),

    generateFromImage: (data) =>
        ipcRenderer.invoke('val:generate-from-image', data)
});
