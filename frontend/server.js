import express from 'express';
import cors from 'cors';
import bodyParser from 'body-parser';
import loggerRouter from './server/logger.js';

const app = express();
const PORT = 3001;

app.use(cors());
app.use(bodyParser.json());

// Подключаем логгер
app.use('/api', loggerRouter);

// Запускаем сервер
app.listen(PORT, () => {
    console.log(`✅ Сервер логирования запущен на http://localhost:${PORT}`);
});
