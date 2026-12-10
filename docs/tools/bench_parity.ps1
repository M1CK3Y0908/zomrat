# Runs BusParityBench cases in isolated JVMs and prints a comparison table.
$ErrorActionPreference = 'Continue'
$java = 'C:\Program Files\Eclipse Adoptium\jdk-8.0.502.7-hotspot\bin\java.exe'
$cp = 'F:\Projects\zomrat\build\classes\java\main'
$iterations = 3000000

$rows = @()
foreach ($n in @(1, 4, 8)) {
    foreach ($impl in @('legacy', 'new')) {
        $values = @()
        for ($rep = 0; $rep -lt 2; $rep++) {
            $out = & $java -Xmx512m -XX:+UseSerialGC -cp $cp dev.m1ckey.zombies.test.BusParityBench $impl $n $iterations 2>$null
            $line = ($out | Where-Object { $_ -match "^(legacy|new),$n," } | Select-Object -First 1)
            if ($line) {
                $parts = $line -split ','
                $values += [double]$parts[2]
            }
        }
        if ($values.Count -gt 0) {
            $rows += [pscustomobject]@{
                impl      = $impl
                listeners = $n
                best      = ($values | Measure-Object -Minimum).Minimum
                runs      = ($values -join ' / ')
            }
        }
    }
}

$rows | Sort-Object listeners, impl | Format-Table -AutoSize | Out-String -Width 120
