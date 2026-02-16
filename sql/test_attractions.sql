-- 插入测试景点数据
USE travel_social;

-- 北京的景点
INSERT INTO attractions (city_id, name, description, images, tags, rating, address, opening_hours, ticket_price) VALUES
(1, '故宫', '明清两代的皇家宫殿，世界文化遗产', '["https://example.com/gugong1.jpg", "https://example.com/gugong2.jpg"]', '["历史", "文化", "建筑"]', 4.8, '北京市东城区景山前街4号', '08:30-17:00', '60元'),
(1, '长城', '世界七大奇迹之一，中国的象征', '["https://example.com/changcheng1.jpg"]', '["历史", "风景", "爬山"]', 4.9, '北京市延庆区八达岭镇', '07:00-18:00', '40元'),
(1, '颐和园', '中国现存规模最大的皇家园林', '["https://example.com/yiheyuan1.jpg"]', '["风景", "历史", "园林"]', 4.7, '北京市海淀区新建宫门路19号', '06:30-18:00', '30元');

-- 上海的景点
INSERT INTO attractions (city_id, name, description, images, tags, rating, address, opening_hours, ticket_price) VALUES
(2, '外滩', '上海的标志性景观，万国建筑博览群', '["https://example.com/waitan1.jpg"]', '["风景", "历史", "夜景"]', 4.7, '上海市黄浦区中山东一路', '全天开放', '免费'),
(2, '东方明珠', '上海地标性建筑', '["https://example.com/dongfang1.jpg"]', '["风景", "现代", "观光"]', 4.6, '上海市浦东新区世纪大道1号', '08:00-22:00', '180元');

-- 杭州的景点
INSERT INTO attractions (city_id, name, description, images, tags, rating, address, opening_hours, ticket_price) VALUES
(3, '西湖', '世界文化遗产，人间天堂', '["https://example.com/xihu1.jpg"]', '["风景", "自然", "历史"]', 4.9, '浙江省杭州市西湖区龙井路1号', '全天开放', '免费'),
(3, '灵隐寺', '中国佛教著名寺院', '["https://example.com/lingyin1.jpg"]', '["历史", "宗教", "文化"]', 4.7, '浙江省杭州市西湖区灵隐路法云弄1号', '07:00-18:00', '45元');

-- 成都的景点
INSERT INTO attractions (city_id, name, description, images, tags, rating, address, opening_hours, ticket_price) VALUES
(4, '大熊猫繁育研究基地', '观赏国宝大熊猫的最佳地点', '["https://example.com/panda1.jpg"]', '["动物", "亲子", "自然"]', 4.8, '四川省成都市成华区外北三环熊猫大道1375号', '07:30-18:00', '58元'),
(4, '宽窄巷子', '成都历史文化街区，品味老成都', '["https://example.com/kuanzhai1.jpg"]', '["美食", "历史", "购物"]', 4.6, '四川省成都市青羊区长顺上街127号', '全天开放', '免费');

-- 西安的景点
INSERT INTO attractions (city_id, name, description, images, tags, rating, address, opening_hours, ticket_price) VALUES
(5, '兵马俑', '世界第八大奇迹，秦始皇陵的陪葬坑', '["https://example.com/bingmayong1.jpg"]', '["历史", "文化", "考古"]', 4.9, '陕西省西安市临潼区秦陵北路', '08:30-17:30', '120元'),
(5, '大雁塔', '唐代佛教建筑艺术杰作', '["https://example.com/dayanta1.jpg"]', '["历史", "宗教", "建筑"]', 4.7, '陕西省西安市雁塔区雁塔路', '08:00-18:00', '50元');

COMMIT;
