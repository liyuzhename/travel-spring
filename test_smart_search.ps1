$BASE = "http://localhost:8080/api"
$PASS = 0
$FAIL = 0

function Check {
    param([string]$Label, [bool]$Result, [string]$Info = "")
    if ($Result) {
        Write-Host "  [PASS] $Label $Info" -ForegroundColor Green
        $script:PASS++
    } else {
        Write-Host "  [FAIL] $Label $Info" -ForegroundColor Red
        $script:FAIL++
    }
}

# ============================================================
# Test 1: Single attraction keyword - normal search
# ============================================================
Write-Host "`n=== Test 1: Single keyword 'Forbidden' ===" -ForegroundColor Cyan
$r1 = Invoke-RestMethod -Uri "$BASE/attraction/list?keyword=Forbidden&page=1&size=5"
Check "Single keyword works" ($r1.data.total -gt 0) "total=$($r1.data.total)"

# ============================================================
# Test 2: Attraction list - no keyword (baseline)
# ============================================================
Write-Host "`n=== Test 2: All attractions (no keyword) ===" -ForegroundColor Cyan
$r2 = Invoke-RestMethod -Uri "$BASE/attraction/list?page=1&size=50"
Check "Total 50 attractions" ($r2.data.total -eq 50) "total=$($r2.data.total)"

# ============================================================
# Test 3: Smart split - Chinese city + English attraction
# City id=1 is Beijing (北京), attractions: Forbidden City, Great Wall
# Combined keyword: 北京 + Forbidden => smart split at i=2 => cityPart=北京, attrPart=Forbidden
# ============================================================
Write-Host "`n=== Test 3: Smart split search ===" -ForegroundColor Cyan
$kw = [System.Uri]::EscapeDataString("北京Forbidden")
$r3 = Invoke-RestMethod -Uri "$BASE/attraction/list?keyword=$kw&page=1&size=5"
Check "北京Forbidden smart split" ($r3.data.total -gt 0) "total=$($r3.data.total)"
if ($r3.data.total -gt 0) {
    Write-Host "    Results: $(($r3.data.records | ForEach-Object { $_.name }) -join ', ')"
}

# ============================================================
# Test 4: Smart split - another combination
# City id=2 is Shanghai (上海), attraction: The Bund
# ============================================================
Write-Host "`n=== Test 4: Smart split (上海Bund) ===" -ForegroundColor Cyan
$kw4 = [System.Uri]::EscapeDataString("上海Bund")
$r4 = Invoke-RestMethod -Uri "$BASE/attraction/list?keyword=$kw4&page=1&size=5"
Check "上海Bund smart split" ($r4.data.total -gt 0) "total=$($r4.data.total)"
if ($r4.data.total -gt 0) {
    Write-Host "    Results: $(($r4.data.records | ForEach-Object { $_.name }) -join ', ')"
}

# ============================================================
# Test 5: Verify no false positives - keyword with no match
# ============================================================
Write-Host "`n=== Test 5: No match keyword ===" -ForegroundColor Cyan
$r5 = Invoke-RestMethod -Uri "$BASE/attraction/list?keyword=XYZNOTEXIST&page=1&size=5"
Check "Non-existent keyword returns 0" ($r5.data.total -eq 0) "total=$($r5.data.total)"

# ============================================================
# Test 6: Admin permission check (regression)
# ============================================================
Write-Host "`n=== Test 6: Admin permission (regression) ===" -ForegroundColor Cyan
$lr = Invoke-RestMethod -Uri "$BASE/user/login" -Method Post -ContentType "application/json" `
    -Body '{"account":"admintest","password":"Test1234"}'
$token = $lr.data.token
$rs = Invoke-RestMethod -Uri "$BASE/admin/statistics" -Method Get `
    -Headers @{Authorization="Bearer $token"}
Check "Admin access statistics" ($rs.code -eq 200) "code=$($rs.code)"

try {
    Invoke-RestMethod -Uri "$BASE/admin/statistics" -Method Get | Out-Null
    Check "No-token blocked" $false
} catch {
    $code = $_.Exception.Response.StatusCode.value__
    Check "No-token returns 401" ($code -eq 401) "HTTP=$code"
}

# ============================================================
# Test 7: User search API (regression)
# ============================================================
Write-Host "`n=== Test 7: User search API (regression) ===" -ForegroundColor Cyan
$us = Invoke-RestMethod -Uri "$BASE/user/search?keyword=admin&currentUserId=99"
Check "User search works" ($us.code -eq 200 -and $us.data.total -gt 0) "total=$($us.data.total)"

# ============================================================
# Summary
# ============================================================
Write-Host "`n============================================" -ForegroundColor White
$color = if ($FAIL -eq 0) { "Green" } else { "Yellow" }
Write-Host "  PASS: $PASS   FAIL: $FAIL" -ForegroundColor $color
Write-Host "============================================`n" -ForegroundColor White
