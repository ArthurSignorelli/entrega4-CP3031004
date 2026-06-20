const express = require('express');
const axios = require('axios');
const path = require('path');

const app = express();
const PORT = 3000;
const USER_SERVICE_URL = 'http://localhost:8081';

app.use(express.urlencoded({ extended: true }));
app.use(express.json());
app.use(express.static(path.join(__dirname, 'public')));

// GET / → index.html
app.get('/', (req, res) => {
    res.sendFile(path.join(__dirname, 'public', 'index.html'));
});

// POST /send-code → solicita código OTP
app.post('/send-code', async (req, res) => {
    const { email } = req.body;
    try {
        await axios.post(`${USER_SERVICE_URL}/auth/request-code`, { email });
        res.redirect(`/verify?email=${encodeURIComponent(email)}`);
    } catch (error) {
        console.error('Erro ao solicitar código:', error.message);
        res.redirect(`/?error=Erro+ao+enviar+código.+Tente+novamente.`);
    }
});

// GET /verify → verify.html
app.get('/verify', (req, res) => {
    res.sendFile(path.join(__dirname, 'public', 'verify.html'));
});

// POST /verify-code → valida código, salva JWT, redireciona para /register
app.post('/verify-code', async (req, res) => {
    const { email, code } = req.body;
    try {
        const response = await axios.post(`${USER_SERVICE_URL}/auth/verify-code`, { email, code });
        const data = response.data;

        if (data.token) {
            // Salvar token no sessionStorage e redirecionar para /register
            res.send(`
                <!DOCTYPE html>
                <html lang="pt-BR">
                <head><meta charset="UTF-8"><title>Redirecionando...</title></head>
                <body>
                    <script>
                        sessionStorage.setItem('token', '${data.token}');
                        sessionStorage.setItem('email', '${email}');
                        window.location.href = '/register';
                    </script>
                </body>
                </html>
            `);
        } else {
            res.redirect(`/verify?email=${encodeURIComponent(email)}&error=Código+inválido+ou+expirado`);
        }
    } catch (error) {
        console.error('Erro ao verificar código:', error.message);
        res.redirect(`/verify?email=${encodeURIComponent(email)}&error=Código+inválido+ou+expirado`);
    }
});

// GET /register → register.html
app.get('/register', (req, res) => {
    res.sendFile(path.join(__dirname, 'public', 'register.html'));
});

// POST /register → envia nome e role para user-service com JWT
app.post('/register', async (req, res) => {
    const { name, role, token } = req.body;
    try {
        await axios.post(
            `${USER_SERVICE_URL}/users/update-profile`,
            { name, role },
            { headers: { Authorization: `Bearer ${token}` } }
        );
        // Salvar token e redirecionar com token na URL para o dashboard poder pegar
        res.send(`
            <!DOCTYPE html>
            <html lang="pt-BR">
            <head><meta charset="UTF-8"><title>Redirecionando...</title></head>
            <body>
                <script>
                    sessionStorage.setItem('token', '${token}');
                    window.location.href = '/dashboard';
                </script>
            </body>
            </html>
        `);
    } catch (error) {
        console.error('Erro ao atualizar perfil:', error.message);
        res.redirect(`/register?error=Erro+ao+salvar+perfil.+Tente+novamente.`);
    }
});

// GET /dashboard → dashboard.html
app.get('/dashboard', (req, res) => {
    res.sendFile(path.join(__dirname, 'public', 'dashboard.html'));
});

// GET /api/protected → proxy para /users/test/customer no user-service
app.get('/api/protected', async (req, res) => {
    const token = req.headers.authorization;
    try {
        const response = await axios.get(`${USER_SERVICE_URL}/users/test/customer`, {
            headers: { Authorization: token }
        });
        res.json({ success: true, message: response.data });
    } catch (error) {
        const status = error.response?.status || 500;
        const msg = error.response?.data || 'Erro ao acessar endpoint protegido';
        res.status(status).json({ success: false, message: msg });
    }
});

// GET /api/me → proxy para /users/me no user-service
app.get('/api/me', async (req, res) => {
    const token = req.headers.authorization;
    try {
        const response = await axios.get(`${USER_SERVICE_URL}/users/me`, {
            headers: { Authorization: token }
        });
        res.json(response.data);
    } catch (error) {
        const status = error.response?.status || 500;
        res.status(status).json({ error: 'Erro ao buscar perfil' });
    }
});

app.listen(PORT, () => {
    console.log(`Frontend rodando em http://localhost:${PORT}`);
});
