$ErrorActionPreference = 'Continue'
$curl = 'C:\Windows\System32\curl.exe'
$token = $null
for ($i = 0; $i -lt 10 -and -not $token; $i++) {
    $fill = "protocol=https`nhost=github.com`n" | git credential fill 2>$null
    $m = $fill | Select-String -Pattern '^password=(.+)$'
    if ($m) { $token = $m.Matches[0].Groups[1].Value }
    else { Start-Sleep -Seconds 30 }
}
if (-not $token) { Write-Output 'NO_TOKEN'; exit 1 }

$sha1 = git -C 'D:\programs\coding\java\blade-1.20.1' rev-parse HEAD
$sha2 = git -C 'D:\programs\coding\java\blade' rev-parse HEAD
Write-Output ("sha1=" + $sha1.Substring(0,7) + " sha2=" + $sha2.Substring(0,7))

function Update-Ref($tag, $sha) {
    for ($i = 0; $i -lt 20; $i++) {
        $body = '{"sha":"' + $sha + '","force":true}'
        $r = & $curl -s -X PATCH -H ("Authorization: token " + $token) -d $body ("https://api.github.com/repos/lisheng233/SlashExpansion/git/refs/tags/" + $tag)
        if ($r -and $r.Contains($sha)) { Write-Output ("tag " + $tag + " -> " + $sha.Substring(0,7) + " OK"); return $true }
        Write-Output ("tag " + $tag + " retry " + $i)
        Start-Sleep -Seconds 60
    }
    return $false
}

$ok1 = Update-Ref '2.1' $sha1
$ok2 = Update-Ref '1.21.1-2.1' $sha2

# 最后核对 release 资产
$rels = & $curl -s -H ("Authorization: token " + $token) 'https://api.github.com/repos/lisheng233/SlashExpansion/releases?per_page=5'
Write-Output '--- releases ---'
($rels | ConvertFrom-Json) | ForEach-Object {
    Write-Output ($_.tag_name + ' prerelease=' + $_.prerelease + ' assets=' + (($_.assets | ForEach-Object { $_.name }) -join ','))
}
if ($ok1 -and $ok2) { Write-Output 'ALL_DONE' } else { Write-Output 'TAG_REF_FAILED' }
