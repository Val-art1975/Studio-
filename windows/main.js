
const { app, BrowserWindow, ipcMain, dialog } = require('electron');
const path = require('path');

function createWindow() {
    const win = new BrowserWindow({
        width: 1400,
        height: 900,
        minWidth: 900,
        minHeight: 600,
        title: 'AI MULTI STUDIO VAL',
        backgroundColor: '#101426',
        webPreferences: {
            preload: path.join(__dirname, 'preload.js'),
            contextIsolation: true,
            nodeIntegration: false
        }
    });

    win.loadFile(path.join(__dirname, 'index.html'));
}

ipcMain.handle('val:select-image', async () => {
    const result = await dialog.showOpenDialog({
        title: 'Вибери зображення для 3D-моделі',
        properties: ['openFile'],
        filters: [
            {
                name: 'Зображення',
                extensions: ['png', 'jpg', 'jpeg', 'webp']
            }
        ]
    });

    if (result.canceled || !result.filePaths.length) {
        return { success: false, canceled: true };
    }

    return {
        success: true,
        filePath: result.filePaths[0]
    };
});

ipcMain.handle('val:generate-from-image', async (event, data) => {
    return {
        success: false,
        message: 'Підключення локального 3D-генератора ще налаштовується.',
        filePath: data?.filePath || null
    };
});

app.whenReady().then(createWindow);

app.on('window-all-closed', () => {
    if (process.platform !== 'darwin') app.quit();
});
