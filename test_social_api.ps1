# Social Module API Test Script
$base = "http://localhost:8080"
$ok = 0
$fail = 0

function Test-Api {
    param($name, $method, $url, $body = $null)
    try {
        $params = @{
            Uri = $url
            Method = $method
            ContentType = "application/json; charset=utf-8"
            ErrorAction = "Stop"
        }
        if ($body) { $params.Body = ($body | ConvertTo-Json -Depth 5 -Compress) }
        $resp = Invoke-RestMethod @params
        if ($resp.code -eq 200) {
            Write-Host "[PASS] $name" -ForegroundColor Green
            $script:ok++
            return $resp.data
        } else {
            Write-Host "[FAIL] $name => code=$($resp.code) msg=$($resp.message)" -ForegroundColor Red
            $script:fail++
            return $null
        }
    } catch {
        $errMsg = $_.Exception.Message
        Write-Host "[FAIL] $name => $errMsg" -ForegroundColor Red
        $script:fail++
        return $null
    }
}

Write-Host "============================================" -ForegroundColor Yellow
Write-Host "  Part3: Social Module API Test" -ForegroundColor Yellow
Write-Host "============================================" -ForegroundColor Yellow

# --- 3.1 Comment ---
Write-Host "`n[3.1 Comment Feature]" -ForegroundColor Magenta

$c1 = Test-Api "POST comment (user1 -> attraction51)" "POST" "$base/api/comment/1" @{
    attractionId = 51; content = "Great place, highly recommended!"; parentId = 0
}
$cid1 = if ($c1) { $c1.id } else { $null }

$c2 = Test-Api "POST comment (user2 -> attraction51)" "POST" "$base/api/comment/2" @{
    attractionId = 51; content = "Totally agree, scenery is amazing!"; parentId = 0
}

if ($cid1) {
    Test-Api "POST reply comment (user2 -> comment $cid1)" "POST" "$base/api/comment/2" @{
        attractionId = 51; content = "Yes, completely agree with you!"; parentId = $cid1
    } | Out-Null
}

$list = Test-Api "GET attraction comments (sort by time)" "GET" "$base/api/comment/attraction/51?page=1&size=10&sortBy=time"
if ($list) { Write-Host "  => total=$($list.total), replies on 1st=$($list.records[0].replies.Count)" }

Test-Api "GET attraction comments (sort by likes)" "GET" "$base/api/comment/attraction/51?page=1&size=10&sortBy=likes" | Out-Null

# Delete by wrong user (expect fail)
if ($cid1) {
    try {
        $r = Invoke-RestMethod -Uri "$base/api/comment/2/$cid1" -Method DELETE -ErrorAction Stop
        if ($r.code -ne 200) { Write-Host "[PASS] Reject delete other's comment (403)" -ForegroundColor Green; $ok++ }
        else { Write-Host "[FAIL] Should reject delete other's comment" -ForegroundColor Red; $fail++ }
    } catch { Write-Host "[PASS] Reject delete other's comment (exception)" -ForegroundColor Green; $ok++ }
}

if ($cid1) {
    Test-Api "DELETE own comment (user1)" "DELETE" "$base/api/comment/1/$cid1" | Out-Null
}

# --- 3.2 Comment Like ---
Write-Host "`n[3.2 Comment Like Feature]" -ForegroundColor Magenta

$c3 = Test-Api "POST comment (for like test)" "POST" "$base/api/comment/1" @{
    attractionId = 51; content = "Nice spot!"; parentId = 0
}
$likeTarget = if ($c3) { $c3.id } else { 1 }

$like1 = Test-Api "POST like comment (toggle ON)" "POST" "$base/api/comment-like/2/$likeTarget"
Write-Host "  => liked=$like1 (expected: True)"

$chk = Test-Api "GET check is liked" "GET" "$base/api/comment-like/2/$likeTarget/check"
Write-Host "  => isLiked=$chk (expected: True)"

$like2 = Test-Api "POST like comment (toggle OFF)" "POST" "$base/api/comment-like/2/$likeTarget"
Write-Host "  => liked=$like2 (expected: False)"

$listWithLike = Test-Api "GET comments with userId (check isLiked field)" "GET" "$base/api/comment/attraction/51?userId=2"
if ($listWithLike -and $listWithLike.records.Count -gt 0) {
    Write-Host "  => comment[0].likes=$($listWithLike.records[0].likes), isLiked=$($listWithLike.records[0].isLiked)"
}

# --- 3.3 Footprint ---
Write-Host "`n[3.3 Footprint Feature]" -ForegroundColor Magenta

$fp1 = Test-Api "POST footprint (user1 -> attraction47, public)" "POST" "$base/api/footprint/1" @{
    attractionId = 47; visitDate = "2026-02-01"; notes = "Amazing terracotta army!"; isPublic = 1
}

$fp2 = Test-Api "POST footprint (user1 -> attraction51, private)" "POST" "$base/api/footprint/1" @{
    attractionId = 51; visitDate = "2026-02-10"; notes = "Private memory"; isPublic = 0
}

$myFp = Test-Api "GET my footprints (includes private)" "GET" "$base/api/footprint/1/my?page=1&size=10"
if ($myFp) { Write-Host "  => total my footprints=$($myFp.total) (should include private)" }

$pubFp = Test-Api "GET public footprints of user1" "GET" "$base/api/footprint/public/1?page=1&size=10"
if ($pubFp) { Write-Host "  => public footprints=$($pubFp.total) (private excluded)" }

if ($fp2) {
    Test-Api "DELETE footprint (user1)" "DELETE" "$base/api/footprint/1/$($fp2.id)" | Out-Null
}

$myFpAfter = Test-Api "GET my footprints after delete" "GET" "$base/api/footprint/1/my?page=1&size=10"
if ($myFpAfter) { Write-Host "  => total after delete=$($myFpAfter.total) (should be 1 less)" }

# --- 3.4 Private Message ---
Write-Host "`n[3.4 Private Message Feature]" -ForegroundColor Magenta

Test-Api "POST send message (user1 -> user2 #1)" "POST" "$base/api/message/1" @{
    receiverId = 2; content = "Hi, been to that attraction too, beautiful!"
} | Out-Null

Test-Api "POST send message (user1 -> user2 #2)" "POST" "$base/api/message/1" @{
    receiverId = 2; content = "Want to go to West Lake together next time?"
} | Out-Null

Test-Api "POST send message (user2 -> user1)" "POST" "$base/api/message/2" @{
    receiverId = 1; content = "Sure! West Lake is amazing, looking forward to it!"
} | Out-Null

$unread = Test-Api "GET unread count (user1, before read)" "GET" "$base/api/message/1/unread/count"
Write-Host "  => unread for user1=$unread (expected: 1 from user2)"

$convList = Test-Api "GET conversation list (user1)" "GET" "$base/api/message/1/conversations"
if ($convList) { Write-Host "  => conversation count=$($convList.Count)" }

$msgs = Test-Api "GET conversation messages (user1 & user2)" "GET" "$base/api/message/1/conversation/2?page=1&size=20"
if ($msgs) { Write-Host "  => total messages=$($msgs.total) (expected: 3)" }

$unreadAfter = Test-Api "GET unread count after reading" "GET" "$base/api/message/1/unread/count"
Write-Host "  => unread after read=$unreadAfter (expected: 0)"

# Send to self (expect fail)
try {
    $selfMsg = Invoke-RestMethod -Uri "$base/api/message/1" -Method POST -ContentType "application/json" -Body '{"receiverId":1,"content":"test"}' -ErrorAction Stop
    if ($selfMsg.code -ne 200) { Write-Host "[PASS] Reject self message" -ForegroundColor Green; $ok++ }
    else { Write-Host "[FAIL] Should reject self message" -ForegroundColor Red; $fail++ }
} catch { Write-Host "[PASS] Reject self message (exception)" -ForegroundColor Green; $ok++ }

Write-Host "`n============================================" -ForegroundColor Yellow
Write-Host "  RESULT: PASS=$ok  FAIL=$fail" -ForegroundColor $(if ($fail -eq 0) { "Green" } else { "Red" })
Write-Host "============================================" -ForegroundColor Yellow
