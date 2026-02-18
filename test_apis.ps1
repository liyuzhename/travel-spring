# 测试第二部分所有接口的脚本

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "测试社交旅游系统 - 第二部分接口" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 2.1 城市搜索与选择
Write-Host "【2.1 城市搜索与选择】" -ForegroundColor Yellow
Write-Host ""

Write-Host "1. 热门城市列表:" -ForegroundColor Green
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/city/hot?limit=5" -Method GET
$response | ConvertTo-Json -Depth 10
Write-Host ""

Write-Host "2. 城市搜索:" -ForegroundColor Green
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/city/search?keyword=北京" -Method GET
$response | ConvertTo-Json -Depth 10
Write-Host ""

Write-Host "3. 城市详情（含景点列表）:" -ForegroundColor Green
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/city/1" -Method GET
$response | ConvertTo-Json -Depth 10
Write-Host ""

Write-Host "4. 所有城市列表:" -ForegroundColor Green
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/city/list" -Method GET
$response | ConvertTo-Json -Depth 10
Write-Host ""

# 2.2 景点列表与筛选
Write-Host "【2.2 景点列表与筛选】" -ForegroundColor Yellow
Write-Host ""

Write-Host "5. 景点列表（分页）:" -ForegroundColor Green
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/attraction/list?cityId=1&page=1&size=5" -Method GET
$response | ConvertTo-Json -Depth 10
Write-Host ""

Write-Host "6. 景点筛选（按标签）:" -ForegroundColor Green
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/attraction/list?tags=history&page=1&size=5" -Method GET
$response | ConvertTo-Json -Depth 10
Write-Host ""

Write-Host "7. 景点排序（按评分降序）:" -ForegroundColor Green
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/attraction/list?sortBy=rating&sortOrder=desc&page=1&size=5" -Method GET
$response | ConvertTo-Json -Depth 10
Write-Host ""

Write-Host "8. 景点详情:" -ForegroundColor Green
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/attraction/25" -Method GET
$response | ConvertTo-Json -Depth 10
Write-Host ""

# 2.3 基于偏好的智能推荐
Write-Host "【2.3 基于偏好的智能推荐】" -ForegroundColor Yellow
Write-Host ""

Write-Host "9. 智能推荐（全站）:" -ForegroundColor Green
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/attraction/recommend?limit=5" -Method GET
$response | ConvertTo-Json -Depth 10
Write-Host ""

Write-Host "10. 智能推荐（指定城市）:" -ForegroundColor Green
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/attraction/recommend?cityId=1&limit=5" -Method GET
$response | ConvertTo-Json -Depth 10
Write-Host ""

Write-Host "11. 智能推荐（基于用户偏好）:" -ForegroundColor Green
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/attraction/recommend?userId=1&limit=5" -Method GET
$response | ConvertTo-Json -Depth 10
Write-Host ""

# 2.5 热门景点排行榜
Write-Host "【2.5 热门景点排行榜】" -ForegroundColor Yellow
Write-Host ""

Write-Host "12. 热门景点（全站）:" -ForegroundColor Green
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/attraction/hot?limit=10" -Method GET
$response | ConvertTo-Json -Depth 10
Write-Host ""

Write-Host "13. 热门景点（指定城市）:" -ForegroundColor Green
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/attraction/hot?cityId=1&limit=5" -Method GET
$response | ConvertTo-Json -Depth 10
Write-Host ""

# 2.6 相似景点推荐
Write-Host "【2.6 相似景点推荐】" -ForegroundColor Yellow
Write-Host ""

Write-Host "14. 相似景点推荐:" -ForegroundColor Green
$response = Invoke-RestMethod -Uri "http://localhost:8080/api/attraction/25/similar?limit=5" -Method GET
$response | ConvertTo-Json -Depth 10
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "所有测试完成！" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
