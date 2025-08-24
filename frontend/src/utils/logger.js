import axios from 'axios';

class Logger {
    constructor() {
        this.endpoint = '/api/logs'; // Серверный эндпоинт для записи логов
    }

    async log(level, message, data = null) {
        const timestamp = new Date().toISOString();
        const logEntry = {
            level,
            message,
            data,
            timestamp,
        };

        // Отправляем лог на сервер
        try {
            await axios.post(this.endpoint, logEntry);
        } catch (err) {
            console.error('Ошибка отправки лога:', err);
        }

        // Дублируем в консоль
        console[level](`[${timestamp}] [${level.toUpperCase()}] ${message}`, data || '');
    }

    info(message, data = null) {
        this.log('log', message, data);
    }

    warn(message, data = null) {
        this.log('warn', message, data);
    }

    error(message, data = null) {
        this.log('error', message, data);
    }
}

export const logger = new Logger();
