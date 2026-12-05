param(
    [ValidateRange(1, 2147483647)][int]$BookId = 1,
    [ValidateRange(1, 2147483647)][int]$Requests = 50
)

$ports = @(8081, 8083, 8084)
$jobs = for ($i = 0; $i -lt $Requests; $i++) {
    $port = $ports[$i % $ports.Count]
    Start-Job -ArgumentList $port, $BookId -ScriptBlock {
        param($port, $id)
        $body = [IO.Path]::GetTempFileName()
        try {
            $status = & curl.exe -sS --max-time 45 -o $body -w '%{http_code}' -X POST "http://localhost:${port}/api/books/$id/borrow"
            if ($LASTEXITCODE -ne 0) { $status = '000' }
            [PSCustomObject]@{ Port = $port; Status = $status; Body = Get-Content $body -Raw }
        } finally {
            Remove-Item $body
        }
    }
}

try {
    $results = @($jobs | Wait-Job | Receive-Job)
    $success = @($results | Where-Object Status -eq '200').Count
    $conflicts = @($results | Where-Object Status -eq '409').Count
    Write-Host "200 : $success"
    Write-Host "409 : $conflicts"
    Write-Host "Autres : $($Requests - $success - $conflicts)"
    $results
} finally {
    $jobs | Remove-Job -Force
}
