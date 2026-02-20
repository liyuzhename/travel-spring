SELECT COUNT(*) as attraction_count FROM attractions WHERE deleted=0;
SELECT id, name, city_id FROM attractions WHERE deleted=0 LIMIT 5;
SELECT COUNT(*) as city_count FROM cities WHERE deleted=0;
SELECT id, city_name FROM cities WHERE deleted=0;
