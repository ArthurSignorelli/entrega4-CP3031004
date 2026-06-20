# iniciar.ps1 - Script de inicialização da Etapa 4 (Windows PowerShell)
# Execute com: .\iniciar.ps1

Write-Host "Iniciando todos os servicos da Etapa 4..." -ForegroundColor Green
Write-Host ""

$root = Split-Path -Parent $MyInvocation.MyCommand.Path

# Terminal 1: user-service (porta 8081)
Write-Host "Iniciando user-service na porta 8081..." -ForegroundColor Cyan
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$root\user-service'; Write-Host 'USER-SERVICE - porta 8081' -ForegroundColor Cyan; mvn spring-boot:run"

Start-Sleep -Seconds 3

# Terminal 2: email-service (porta 8082)
Write-Host "Iniciando email-service na porta 8082..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$root\email-service'; Write-Host 'EMAIL-SERVICE - porta 8082' -ForegroundColor Yellow; mvn spring-boot:run"

Start-Sleep -Seconds 3

# Terminal 3: frontend (porta 3000)
Write-Host "Iniciando frontend na porta 3000..." -ForegroundColor Magenta
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd '$root\frontend'; Write-Host 'FRONTEND - porta 3000' -ForegroundColor Magenta; npm install; npm start"

Write-Host ""
Write-Host "Aguarde todos os servicos subirem e acesse: http://localhost:3000" -ForegroundColor Green
Write-Host ""
Write-Host "Portas:" -ForegroundColor White
Write-Host "  user-service  -> http://localhost:8081" -ForegroundColor Cyan
Write-Host "  email-service -> http://localhost:8082" -ForegroundColor Yellow
Write-Host "  frontend      -> http://localhost:3000" -ForegroundColor Magenta
