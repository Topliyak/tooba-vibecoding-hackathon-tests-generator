import fs from 'fs';
import path from 'path';
import express from 'express';

const router = express.Router();

// Путь к файлу с логами
const logFilePath = path.resolve('logs.txt');

// Создаём эндпоинт
router.post('/logs', (req, res) => {
    const logEntry = req.body;
    const logLine = `[${logEntry.timestamp}] [${logEntry.level.toUpperCase()}] ${logEntry.message} ${
        logEntry.data ? JSON.stringify(logEntry.data) : ''
    }\n`;

    // Записываем в файл
    fs.appendFile(logFilePath, logLine, (err) => {
        if (err) {
            console.error('Ошибка записи лога:', err);
            return res.status(500).json({ success: false, error: 'Ошибка записи лога' });
        }
        res.json({ success: true });
    });
});

export default router;
