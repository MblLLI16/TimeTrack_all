# Удаление существующих SSH туннелей
Get-Process ssh | Stop-Process -Force

# Создаем SSH-туннели
Start-Process -NoNewWindow -FilePath "powershell" -ArgumentList "-Command", "ssh -L 5433:localhost:5433 root@my-timecheck.ru -N"
Start-Process -NoNewWindow -FilePath "powershell" -ArgumentList "-Command", "ssh -L 5434:localhost:5434 root@my-timecheck.ru -N"
# Даем время на установку туннелей
Start-Sleep -Seconds 5

# Проверка туннелей
$connection1 = Test-NetConnection -ComputerName localhost -Port 5433
$connection2 = Test-NetConnection -ComputerName localhost -Port 5434

if (-not $connection1.TcpTestSucceeded) {
    Write-Host "ПРЕДУПРЕЖДЕНИЕ: TCP connect to (::1 : 5433) failed"
} else {
    Write-Host "SSH туннель для postgresauthservice успешно установлен."
}

if (-not $connection2.TcpTestSucceeded) {
    Write-Host "ПРЕДУПРЕЖДЕНИЕ: TCP connect to (::1 : 5434) failed"
} else {
    Write-Host "SSH туннель для postgresmainservice успешно установлен."
}