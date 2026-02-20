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
# Test 1: Admin login - verify role=1 in response
# ============================================================
Write-Host "`n=== Test 1: Admin login (expect role=1) ===" -ForegroundColor Cyan
$lr = Invoke-RestMethod -Uri "$BASE/user/login" -Method Post -ContentType "application/json" `
    -Body '{"account":"admintest","password":"Test1234"}'
Check "Admin login success" ($lr.code -eq 200)
Check "Response contains role=1" ($lr.data.role -eq 1) "role=$($lr.data.role)"
$adminToken = $lr.data.token

# ============================================================
# Test 2: No token -> 401
# ============================================================
Write-Host "`n=== Test 2: No token access /api/admin (expect 401) ===" -ForegroundColor Cyan
try {
    Invoke-RestMethod -Uri "$BASE/admin/statistics" -Method Get | Out-Null
    Check "Should be blocked (401)" $false "No error thrown"
} catch {
    $code = $_.Exception.Response.StatusCode.value__
    Check "Blocked with 401" ($code -eq 401) "HTTP=$code"
}

# ============================================================
# Test 3: Normal user token -> 403
# ============================================================
Write-Host "`n=== Test 3: Normal user access /api/admin (expect 403) ===" -ForegroundColor Cyan
$lr2 = Invoke-RestMethod -Uri "$BASE/user/login" -Method Post -ContentType "application/json" `
    -Body '{"account":"admintest","password":"Test1234"}'
# Register a fresh normal user for this test
$nr = Invoke-RestMethod -Uri "$BASE/user/register" -Method Post -ContentType "application/json" `
    -Body '{"username":"normaluser99","password":"Test1234","email":"normal99@travel.com","nickname":"Normal"}'
$nlr = Invoke-RestMethod -Uri "$BASE/user/login" -Method Post -ContentType "application/json" `
    -Body '{"account":"normaluser99","password":"Test1234"}'
Check "Normal user login success" ($nlr.code -eq 200)
Check "Normal user role=0" ($nlr.data.role -eq 0) "role=$($nlr.data.role)"
$normalToken = $nlr.data.token
try {
    Invoke-RestMethod -Uri "$BASE/admin/statistics" -Method Get `
        -Headers @{Authorization="Bearer $normalToken"} | Out-Null
    Check "Should be blocked (403)" $false "Not blocked"
} catch {
    $code = $_.Exception.Response.StatusCode.value__
    Check "Blocked with 403" ($code -eq 403) "HTTP=$code"
}

# ============================================================
# Test 4: Admin token -> 200 (access /api/admin/statistics)
# ============================================================
Write-Host "`n=== Test 4: Admin token access /api/admin/statistics (expect 200) ===" -ForegroundColor Cyan
$r = Invoke-RestMethod -Uri "$BASE/admin/statistics" -Method Get `
    -Headers @{Authorization="Bearer $adminToken"}
Check "Admin access allowed" ($r.code -eq 200) "code=$($r.code)"
Check "Statistics data returned" ($r.data -ne $null)

# ============================================================
# Test 5: User search API - keyword match
# ============================================================
Write-Host "`n=== Test 5: User search /api/user/search?keyword=admin ===" -ForegroundColor Cyan
$sr = Invoke-RestMethod -Uri "$BASE/user/search?keyword=admin&currentUserId=99&page=1&size=10" -Method Get
Check "Search returns 200" ($sr.code -eq 200)
Check "Records not null" ($sr.data.records -ne $null)
Check "Found admin users" ($sr.data.total -gt 0) "total=$($sr.data.total)"
Write-Host "    Found users: $(($sr.data.records | ForEach-Object { $_.username }) -join ', ')"

# ============================================================
# Test 6: User search - no keyword (returns all normal users)
# ============================================================
Write-Host "`n=== Test 6: User search - no keyword ===" -ForegroundColor Cyan
$sr2 = Invoke-RestMethod -Uri "$BASE/user/search?currentUserId=1&page=1&size=5" -Method Get
Check "Empty keyword search 200" ($sr2.code -eq 200)
Check "Returns paginated results" ($sr2.data.total -gt 0) "total=$($sr2.data.total)"

# ============================================================
# Test 7: User search - exclude current user
# ============================================================
Write-Host "`n=== Test 7: User search excludes currentUserId=11 ===" -ForegroundColor Cyan
$sr3 = Invoke-RestMethod -Uri "$BASE/user/search?keyword=admintest&currentUserId=11" -Method Get
$found = $sr3.data.records | Where-Object { $_.id -eq 11 }
Check "Self excluded from results" ($found -eq $null) "excluded=$($found -eq $null)"

# ============================================================
# Summary
# ============================================================
Write-Host "`n============================================" -ForegroundColor White
Write-Host "  PASS: $PASS   FAIL: $FAIL" -ForegroundColor $(if ($FAIL -eq 0) { "Green" } else { "Yellow" })
Write-Host "============================================`n" -ForegroundColor White
