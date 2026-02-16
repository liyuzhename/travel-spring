USE travel_social;

INSERT INTO attractions (city_id, name, description, images, tags, rating, address) VALUES
(1, 'Forbidden City', 'Imperial Palace of Ming and Qing Dynasties', '["https://example.com/palace.jpg"]', '["history", "culture"]', 4.8, 'Beijing'),
(1, 'Great Wall', 'One of the Seven Wonders of the World', '["https://example.com/wall.jpg"]', '["history", "scenery"]', 4.9, 'Beijing'),
(2, 'The Bund', 'Iconic waterfront area in Shanghai', '["https://example.com/bund.jpg"]', '["scenery", "modern"]', 4.7, 'Shanghai'),
(3, 'West Lake', 'UNESCO World Heritage Site', '["https://example.com/westlake.jpg"]', '["scenery", "nature"]', 4.9, 'Hangzhou'),
(4, 'Panda Base', 'Giant Panda Research Base', '["https://example.com/panda.jpg"]', '["animal", "nature"]', 4.8, 'Chengdu');

COMMIT;
