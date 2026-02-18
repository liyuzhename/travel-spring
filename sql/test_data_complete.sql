USE travel_social;

-- 添加更多北京景点
INSERT INTO attractions (city_id, name, description, images, tags, rating, address, opening_hours, ticket_price, view_count, collect_count, comment_count) VALUES
(1, 'Summer Palace', 'The largest royal garden in China', '["https://picsum.photos/400/300?random=6"]', '["history", "scenery", "garden"]', 4.75, 'Haidian District, Beijing', '06:30-18:00', '30 RMB', 0, 0, 0),
(1, 'Temple of Heaven', 'Ancient imperial worship site', '["https://picsum.photos/400/300?random=7"]', '["history", "culture", "architecture"]', 4.70, 'Dongcheng District, Beijing', '08:00-17:30', '35 RMB', 0, 0, 0),
(1, 'Tiananmen Square', 'World largest city square', '["https://picsum.photos/400/300?random=8"]', '["history", "culture"]', 4.65, 'Dongcheng District, Beijing', '24 hours', 'Free', 0, 0, 0);

-- 添加更多上海景点
INSERT INTO attractions (city_id, name, description, images, tags, rating, address, opening_hours, ticket_price, view_count, collect_count, comment_count) VALUES
(2, 'Oriental Pearl Tower', 'Iconic TV tower and observation deck', '["https://picsum.photos/400/300?random=9"]', '["modern", "scenery", "sightseeing"]', 4.60, 'Pudong District, Shanghai', '08:00-22:00', '180 RMB', 0, 0, 0),
(2, 'Yu Garden', 'Classical Chinese garden', '["https://picsum.photos/400/300?random=10"]', '["history", "garden", "culture"]', 4.68, 'Huangpu District, Shanghai', '08:30-17:30', '40 RMB', 0, 0, 0),
(2, 'Shanghai Museum', 'Ancient Chinese art museum', '["https://picsum.photos/400/300?random=11"]', '["culture", "art", "history"]', 4.72, 'Huangpu District, Shanghai', '09:00-17:00', 'Free', 0, 0, 0);

-- 添加更多杭州景点
INSERT INTO attractions (city_id, name, description, images, tags, rating, address, opening_hours, ticket_price, view_count, collect_count, comment_count) VALUES
(3, 'Lingyin Temple', 'Famous Buddhist temple in China', '["https://picsum.photos/400/300?random=12"]', '["history", "religion", "culture"]', 4.73, 'Xihu District, Hangzhou', '07:00-18:00', '45 RMB', 0, 0, 0),
(3, 'Hefang Street', 'Historic pedestrian street', '["https://picsum.photos/400/300?random=13"]', '["food", "shopping", "culture"]', 4.55, 'Shangcheng District, Hangzhou', '24 hours', 'Free', 0, 0, 0),
(3, 'Leifeng Pagoda', 'Historic pagoda by West Lake', '["https://picsum.photos/400/300?random=14"]', '["history", "scenery", "architecture"]', 4.62, 'Xihu District, Hangzhou', '08:00-17:30', '40 RMB', 0, 0, 0);

-- 添加更多成都景点
INSERT INTO attractions (city_id, name, description, images, tags, rating, address, opening_hours, ticket_price, view_count, collect_count, comment_count) VALUES
(4, 'Jinli Ancient Street', 'Traditional Sichuan style street', '["https://picsum.photos/400/300?random=15"]', '["food", "shopping", "culture"]', 4.58, 'Wuhou District, Chengdu', '24 hours', 'Free', 0, 0, 0),
(4, 'Wuhou Shrine', 'Temple dedicated to Zhuge Liang', '["https://picsum.photos/400/300?random=16"]', '["history", "culture"]', 4.66, 'Wuhou District, Chengdu', '08:00-18:00', '50 RMB', 0, 0, 0),
(4, 'Dujiangyan', 'Ancient irrigation system, UNESCO site', '["https://picsum.photos/400/300?random=17"]', '["history", "scenery", "engineering"]', 4.80, 'Dujiangyan City, Chengdu', '08:00-17:30', '80 RMB', 0, 0, 0);

-- 添加西安景点
INSERT INTO attractions (city_id, name, description, images, tags, rating, address, opening_hours, ticket_price, view_count, collect_count, comment_count) VALUES
(5, 'Giant Wild Goose Pagoda', 'Tang Dynasty Buddhist pagoda', '["https://picsum.photos/400/300?random=18"]', '["history", "religion", "architecture"]', 4.71, 'Yanta District, Xian', '08:00-18:00', '50 RMB', 0, 0, 0),
(5, 'Ancient City Wall', 'Best preserved ancient city wall', '["https://picsum.photos/400/300?random=19"]', '["history", "architecture", "cycling"]', 4.76, 'Central Xian', '08:00-22:00', '54 RMB', 0, 0, 0),
(5, 'Muslim Quarter', 'Historic Muslim neighborhood', '["https://picsum.photos/400/300?random=20"]', '["food", "culture", "shopping"]', 4.64, 'Lianhu District, Xian', '24 hours', 'Free', 0, 0, 0);

-- 更新城市封面图
UPDATE cities SET cover_image = 'https://picsum.photos/600/400?random=1' WHERE id = 1;
UPDATE cities SET cover_image = 'https://picsum.photos/600/400?random=2' WHERE id = 2;
UPDATE cities SET cover_image = 'https://picsum.photos/600/400?random=3' WHERE id = 3;
UPDATE cities SET cover_image = 'https://picsum.photos/600/400?random=4' WHERE id = 4;
UPDATE cities SET cover_image = 'https://picsum.photos/600/400?random=5' WHERE id = 5;

COMMIT;
