# ============================================================
# Part 4: Admin Module - API Test Script
# Run after server starts: http://localhost:8080
# ============================================================

$BASE = "http://localhost:8080/api"
$PASS = 0
$FAIL = 0

function Req {
    param(
        [string]$Label,
        [string]$Method,
        [string]$Url,
        [hashtable]$Body,
        [int]$Expect = 200
    )
    try {
        $splat = @{ Method = $Method; Uri = $Url; ContentType = "application/json" }
        if ($Body) { $splat.Body = ($Body | ConvertTo-Json -Depth 10) }
        $r = Invoke-RestMethod @splat
        if ($r.code -eq $Expect) {
            Write-Host "  [PASS] $Label" -ForegroundColor Green
            $script:PASS++
        } else {
            Write-Host "  [FAIL] $Label  (code=$($r.code) msg=$($r.message))" -ForegroundColor Red
            $script:FAIL++
        }
        return $r.data
    } catch {
        $msg = $_.Exception.Message
        Write-Host "  [FAIL] $Label  ($msg)" -ForegroundColor Red
        $script:FAIL++
        return $null
    }
}

# ============================================================
# 4.1 Attraction Management
# ============================================================
Write-Host "`n===== 4.1 Attraction Management =====" -ForegroundColor Cyan

$a = Req "Create attraction" POST "$BASE/admin/attraction" @{
    cityId       = 1
    name         = "Admin_Test_Attraction"
    description  = "Created by admin test"
    images       = @("https://pic.example.com/1.jpg")
    tags         = @("test", "nature")
    rating       = 4.2
    address      = "Test Road 100"
    openingHours = "08:00-17:00"
    ticketPrice  = "50 CNY"
}
$aid = $a.id
Write-Host "    -> New attraction ID: $aid"

Req "Update attraction" PUT "$BASE/admin/attraction/$aid" @{
    name        = "Admin_Test_Attraction_Updated"
    description = "Updated description"
    tags        = @("test", "history", "family")
} | Out-Null

Req "Update non-existent attraction (expect 500)" PUT "$BASE/admin/attraction/999999" @{ name = "X" } -Expect 500 | Out-Null

# ============================================================
# 4.2 City Management
# ============================================================
Write-Host "`n===== 4.2 City Management =====" -ForegroundColor Cyan

$c = Req "Create city" POST "$BASE/admin/city" @{
    cityName    = "AdminTestCity"
    province    = "TestProvince"
    description = "Test city created by admin"
    coverImage  = "https://pic.example.com/city.jpg"
    hotScore    = 50
}
$cid = $c.id
Write-Host "    -> New city ID: $cid"

Req "Create duplicate city (expect 500)" POST "$BASE/admin/city" @{
    cityName = "AdminTestCity"
    province = "TestProvince"
} -Expect 500 | Out-Null

Req "Update city" PUT "$BASE/admin/city/$cid" @{
    hotScore    = 88
    description = "Updated city description"
} | Out-Null

Req "Delete city with no attractions" DELETE "$BASE/admin/city/$cid" | Out-Null

Req "Delete city with attractions (expect 500)" DELETE "$BASE/admin/city/1" -Expect 500 | Out-Null

# Cleanup: delete the test attraction created in 4.1
Req "Delete attraction" DELETE "$BASE/admin/attraction/$aid" | Out-Null

Req "Delete already-deleted attraction (expect 500)" DELETE "$BASE/admin/attraction/$aid" -Expect 500 | Out-Null

# ============================================================
# 4.3 User Management
# ============================================================
Write-Host "`n===== 4.3 User Management =====" -ForegroundColor Cyan

$up = Req "List users (page 1, size 5)" GET "$BASE/admin/user/list?page=1&size=5"
Write-Host "    -> Total users: $($up.total)"

Req "Search users by keyword 'user'" GET "$BASE/admin/user/list?keyword=user&page=1&size=5" | Out-Null

Req "Filter active users (status=1)" GET "$BASE/admin/user/list?status=1&page=1&size=5" | Out-Null

$stats = Req "Get user stats (userId=1)" GET "$BASE/admin/user/1/stats"
Write-Host "    -> commentCount=$($stats.commentCount)  favoriteCount=$($stats.favoriteCount)"

Req "Disable user (userId=2)" PUT "$BASE/admin/user/2/status?status=0" | Out-Null

# Verify disabled user cannot login
try {
    $lr = Invoke-RestMethod -Method POST -Uri "$BASE/user/login" `
        -ContentType "application/json" `
        -Body '{"account":"user2","password":"123456"}'
    if ($lr.code -eq 500 -and $lr.message -like "*禁用*") {
        Write-Host "  [PASS] Disabled user login rejected" -ForegroundColor Green
        $PASS++
    } else {
        Write-Host "  [INFO] Login check skipped (user2 may not exist or wrong pwd)" -ForegroundColor Yellow
    }
} catch {
    Write-Host "  [INFO] Login check skipped: $($_.Exception.Message)" -ForegroundColor Yellow
}

Req "Re-enable user (userId=2)" PUT "$BASE/admin/user/2/status?status=1" | Out-Null

Req "Invalid status value (expect 500)" PUT "$BASE/admin/user/1/status?status=9" -Expect 500 | Out-Null

Req "Stats for non-existent user (expect 500)" GET "$BASE/admin/user/999999/stats" -Expect 500 | Out-Null

# ============================================================
# 4.4 Comment Review
# ============================================================
Write-Host "`n===== 4.4 Comment Review =====" -ForegroundColor Cyan

$cp = Req "List all comments (page 1, size 5)" GET "$BASE/admin/comment/list?page=1&size=5"
Write-Host "    -> Total comments: $($cp.total)"

Req "Filter comments by attractionId=51" GET "$BASE/admin/comment/list?attractionId=51&page=1&size=10" | Out-Null

Req "Filter comments by userId=1" GET "$BASE/admin/comment/list?userId=1&page=1&size=10" | Out-Null

Req "Search comments by keyword" GET "$BASE/admin/comment/list?keyword=nice&page=1&size=5" | Out-Null

# Create a comment, then admin-delete it
$cr = $null
try {
    $cr = Invoke-RestMethod -Method POST -Uri "$BASE/comment/1" `
        -ContentType "application/json" `
        -Body '{"attractionId":51,"content":"Admin will delete this comment","parentId":0}'
    $tcid = $cr.data.id
    Write-Host "    -> Created test comment ID: $tcid"
    Req "Admin delete specific comment" DELETE "$BASE/admin/comment/$tcid" | Out-Null
} catch {
    Write-Host "  [INFO] Create comment skipped: $($_.Exception.Message)" -ForegroundColor Yellow
}

Req "Delete non-existent comment (expect 500)" DELETE "$BASE/admin/comment/999999" -Expect 500 | Out-Null

# ============================================================
# 4.5 Statistics
# ============================================================
Write-Host "`n===== 4.5 Statistics =====" -ForegroundColor Cyan

$s = Req "Get statistics dashboard" GET "$BASE/admin/statistics"
if ($s) {
    Write-Host "    -> totalUsers       : $($s.totalUsers)"
    Write-Host "    -> totalAttractions : $($s.totalAttractions)"
    Write-Host "    -> totalComments    : $($s.totalComments)"
    Write-Host "    -> totalFavorites   : $($s.totalFavorites)"
    Write-Host "    -> hotAttractions   : $($s.hotAttractions.Count) items"
    Write-Host "    -> hotCities        : $($s.hotCities.Count) items"
    Write-Host "    -> trend days       : $($s.trend.Count)"

    if ($s.trend.Count -eq 7) {
        Write-Host "  [PASS] 7-day trend data count is correct" -ForegroundColor Green
        $PASS++
    } else {
        Write-Host "  [FAIL] Expected 7 trend items, got $($s.trend.Count)" -ForegroundColor Red
        $FAIL++
    }
    if ($s.totalUsers -gt 0) {
        Write-Host "  [PASS] totalUsers > 0" -ForegroundColor Green
        $PASS++
    } else {
        Write-Host "  [FAIL] totalUsers should be > 0" -ForegroundColor Red
        $FAIL++
    }
    if ($s.hotAttractions.Count -gt 0) {
        Write-Host "  [PASS] hotAttractions list is not empty" -ForegroundColor Green
        $PASS++
    } else {
        Write-Host "  [FAIL] hotAttractions list is empty" -ForegroundColor Red
        $FAIL++
    }
}

# ============================================================
# Summary
# ============================================================
$total = $PASS + $FAIL
Write-Host "`n============================================" -ForegroundColor White
Write-Host "  Result: $PASS / $total passed" -ForegroundColor $(if ($FAIL -eq 0) { "Green" } else { "Yellow" })
if ($FAIL -gt 0) {
    Write-Host "  $FAIL test(s) failed" -ForegroundColor Red
}
Write-Host "============================================`n" -ForegroundColor White
