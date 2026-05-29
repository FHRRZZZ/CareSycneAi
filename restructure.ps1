$base = "d:\PROJEK\FIX PROJECT\src\com\klinik"

New-Item -ItemType Directory -Force -Path "$base\pasien" | Out-Null
New-Item -ItemType Directory -Force -Path "$base\dokter" | Out-Null
New-Item -ItemType Directory -Force -Path "$base\janjitemu" | Out-Null
New-Item -ItemType Directory -Force -Path "$base\rekammedis" | Out-Null

function Move-AndUpdate {
    param($fileName, $oldFolder, $newFolder, $newPackage)
    
    $source = "$base\$oldFolder\$fileName"
    $dest = "$base\$newFolder\$fileName"
    
    if (Test-Path $source) {
        Move-Item -Path $source -Destination $dest -Force
        
        $content = Get-Content $dest -Raw
        $content = $content -replace "(?m)^package com\.klinik\.(model|dao);", "package $newPackage;"
        $content = $content -replace "(?m)^import com\.klinik\.model\.Pasien;\r?\n?", ""
        $content | Set-Content $dest
    }
}

Move-AndUpdate "Pasien.java" "model" "pasien" "com.klinik.pasien"
Move-AndUpdate "PasienDAO.java" "dao" "pasien" "com.klinik.pasien"

Move-AndUpdate "Dokter.java" "model" "dokter" "com.klinik.dokter"
Move-AndUpdate "Spesialisasi.java" "model" "dokter" "com.klinik.dokter"

Move-AndUpdate "JanjiTemu.java" "model" "janjitemu" "com.klinik.janjitemu"

Move-AndUpdate "RekamMedis.java" "model" "rekammedis" "com.klinik.rekammedis"
Move-AndUpdate "ResepObat.java" "model" "rekammedis" "com.klinik.rekammedis"

if (Test-Path "$base\model") {
    if ((Get-ChildItem "$base\model").Count -eq 0) { Remove-Item "$base\model" -Force }
}
if (Test-Path "$base\dao") {
    if ((Get-ChildItem "$base\dao").Count -eq 0) { Remove-Item "$base\dao" -Force }
}
