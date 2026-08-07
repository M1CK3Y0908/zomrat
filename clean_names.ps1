$lines = Get-Content 'names.txt' -Encoding UTF8
$cleaned = @()
foreach ($line in $lines) {
    # Replace any character that is NOT a Unicode letter, digit, underscore, or dollar sign
    $c = $line -replace '[^\p{L}\p{N}_$]', '_'
    # Collapse multiple underscores
    $c = $c -replace '_{2,}', '_'
    # Trim leading/trailing underscores
    $c = $c.Trim('_')
    if ($c.Length -gt 0) {
        $cleaned += $c
    }
}
$cleaned | Set-Content 'names.txt' -Encoding UTF8
Write-Host "Cleaned $($cleaned.Count) lines"
foreach ($i in 0..($cleaned.Count-1)) {
    Write-Host "Line $($i+1): $($cleaned[$i].Length) chars"
}
