-- 主食类
INSERT INTO foods (name, calories, protein, carbohydrates, fat, vitamin_c, dietary_fiber, unit, description, image_url, category) VALUES 
('白米饭（熟）', 116, 2.6, 25.9, 0.3, 0, 0.3, '100g', '主要提供碳水化合物，是中国人的传统主食。含有适量的植物蛋白，易于消化吸收。建议食用时搭配蔬菜和优质蛋白。', 'https://images.unsplash.com/photo-1516684732162-798a0062be99?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80', '主食'),
('全麦面包', 247, 13, 41, 3.3, 0, 7.4, '100g', '富含膳食纤维和B族维生素，比白面包更有营养价值，可以提供持久的能量。', 'https://images.unsplash.com/photo-1509440159596-0249088772ff?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80', '主食'),
('手工面条（干）', 358, 12.4, 72.6, 1.6, 0, 2.8, '100g', '传统面食，富含碳水化合物和植物蛋白。口感筋道，易于消化吸收。建议搭配蔬菜和瘦肉食用，增加营养均衡性。', 'https://images.unsplash.com/photo-1612929633738-8fe44f7ec841?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80', '主食'),
('荞麦面（干）', 340, 10.5, 68, 2.3, 0, 4.3, '100g', '富含优质蛋白质和芦丁，有助于降血压和改善血液循环。是低升糖指数的主食选择，适合糖尿病人食用。', 'https://media.istockphoto.com/id/1535735989/zh/%E7%85%A7%E7%89%87/soba.jpg?s=612x612&w=0&k=20&c=-9fagg7Vc115nnjlxCcKt49dfMIzy_DBYzbBSTnonxI=', '主食'),
('白面馒头', 223, 7.6, 47.0, 1.0, 0, 1.7, '100g', '传统发酵面食，富含碳水化合物和B族维生素。经过发酵后更易消化，适合各年龄段人群食用。', 'https://media.istockphoto.com/id/2229183275/zh/%E7%85%A7%E7%89%87/milk-steamed-bread.jpg?s=612x612&w=0&k=20&c=DR9Wj9jdzGQT31paX47CvGyTKcIrhUEogI5Ua2dRWhY=', '主食'),
('玉米（熟）', 112, 3.7, 22.8, 1.2, 6.8, 2.9, '100g', '富含膳食纤维、维生素和矿物质。含有玉米黄质，有助于保护视力。是粗粮的优质选择。', 'https://images.unsplash.com/photo-1635572228193-2013116ea385?q=80&w=1740&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D', '主食'),
('番薯（熟）', 90, 1.6, 20.7, 0.2, 2.4, 3.0, '100g', '富含膳食纤维和β-胡萝卜素，低脂肪高纤维。有助于促进肠道蠕动，增强免疫力。', 'https://media.istockphoto.com/id/2052083297/zh/%E7%85%A7%E7%89%87/hot-fluffy-stone-baked-sweet-potato.jpg?s=612x612&w=0&k=20&c=SlneQZaOibFDR4ouucWuo0VEiWbKdOwDHnvBlN7otj0=', '主食'),
('土豆（熟）', 76, 2.0, 17.2, 0.1, 19.7, 1.8, '100g', '富含钾和维生素C，是优质的碳水化合物来源。饱腹感强，适合作为主食替代品。', 'https://media.istockphoto.com/id/675072230/zh/%E7%85%A7%E7%89%87/%E9%A6%AC%E9%88%B4%E8%96%AF.jpg?s=612x612&w=0&k=20&c=8GoOILQjb-OBICj0TPHNxyKNlnQUipnfXWY5uzJbP6k=', '主食');

-- 禽肉类
INSERT INTO foods (name, calories, protein, carbohydrates, fat, vitamin_c, dietary_fiber, unit, description, image_url, category) VALUES 
('鸡胸肉（熟）', 165, 31, 0, 3.6, 0, 0, '100g', '优质蛋白质来源，脂肪含量低，适合健身人士食用。', 'https://media.istockphoto.com/id/508326968/zh/%E7%85%A7%E7%89%87/grilled-chicken-fillets.jpg?s=612x612&w=0&k=20&c=OJGiPb_ILPxAY6P2KDRortwf_nQ9Djn1pfnBN3JYhPU=', '禽肉'),
('瘦猪肉（生)', 143, 20, 0, 10, 0, 0, '100g', '常见的肉类蛋白质来源，含有丰富的维生素B1。', 'https://images.unsplash.com/photo-1602470520998-f4a52199a3d6?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80', '禽肉'),
('瘦牛肉（熟）', 250, 26, 0, 15, 0, 0, '100g', '富含优质蛋白质、铁质和维生素B12，有助于预防贫血。', 'https://images.unsplash.com/photo-1588168333986-5078d3ae3976?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80', '禽肉'),
('鸡蛋（熟）', 151, 12.8, 1.1, 10.0, 0, 0, '100g', '营养全面的优质蛋白质来源，富含卵磷脂和多种维生素。适合各种烹饪方式，是早餐的理想选择。', 'https://images.unsplash.com/photo-1586716246449-f7419351c8f6?q=80&w=1758&auto=format&fit=crop&ixlib=rb-4.1.0&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D', '禽肉'),
('鸭胸肉（熟）', 132, 23.5, 0, 4.5, 0, 0, '100g', '蛋白质含量高，脂肪适中。富含B族维生素和铁质，肉质鲜嫩，适合煎烤烹饪。', 'https://media.istockphoto.com/id/1035031870/zh/%E7%85%A7%E7%89%87/%E8%88%B9%E4%B8%8A%E7%9A%84%E9%B4%A8%E9%AD%9A%E7%89%87%E5%88%87%E5%89%B2.jpg?s=612x612&w=0&k=20&c=rYUYTJiy2zFumSwS_2XryYDcsGg-Xj8dSzXI9MeeHXU=', '禽肉');

-- 水产类
INSERT INTO foods (name, calories, protein, carbohydrates, fat, vitamin_c, dietary_fiber, unit, description, image_url, category) VALUES 
('三文鱼（生）', 208, 20.4, 0, 13.4, 0, 0, '100g', '富含omega-3脂肪酸，有助于心脑血管健康。', 'https://media.istockphoto.com/id/1071096328/zh/%E7%85%A7%E7%89%87/%E6%96%B0%E9%AE%AE%E4%B8%89%E6%96%87%E9%AD%9A%E7%89%87.jpg?s=612x612&w=0&k=20&c=rJwYGtnEwWfA8uYVWGTh8grF6V16J5RH8qSQ718eLLg=', '水产'),
('虾仁（熟）', 90, 18, 0, 2, 0, 0, '100g', '低脂肪高蛋白，含有丰富的蛋白质和矿物质。', 'https://images.unsplash.com/photo-1625943553852-781c6dd46faa?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80', '水产'),
('草鱼（生）', 86, 16.6, 0, 3.1, 0, 0, '100g', '淡水鱼类，肉质细嫩。富含蛋白质和不饱和脂肪酸，有助于降低胆固醇。', 'https://media.istockphoto.com/id/2157437946/zh/%E7%85%A7%E7%89%87/white-grass-carp-isolated-on-a-white-background.jpg?s=612x612&w=0&k=20&c=B0sX7ClU_7nPpmRBoZcDHuxoPW3vIfPW5z-EV1e_h6E=', '水产'),
('鲫鱼（生）', 108, 17.1, 0, 2.7, 0, 0, '100g', '低脂高蛋白的淡水鱼，富含优质蛋白质和钙质。有健脾利湿的功效，适合煲汤。', 'https://media.istockphoto.com/id/1482972159/zh/%E7%85%A7%E7%89%87/crucian-carp-fish-on-a-white-background.jpg?s=612x612&w=0&k=20&c=1pybDbQ6S0uu500U2pKbI9mb82EGjLnYTzHF4JTRtSA=', '水产'),
('带鱼（生）', 127, 18.4, 0, 4.2, 0, 0, '100g', '深海鱼类，富含DHA和EPA，有助于大脑发育。含有丰富的不饱和脂肪酸和矿物质。', 'https://media.istockphoto.com/id/510860108/zh/%E7%85%A7%E7%89%87/asian-ribbon-fish.jpg?s=612x612&w=0&k=20&c=I135tMTUkEAEq_XvNtvp_bKAcjSw-HFCgaSBzetPjYM=', '水产'),
('鲈鱼（生）', 105, 18.6, 0, 3.4, 0, 0, '100g', '优质淡水鱼类，肉质鲜嫩细腻。富含蛋白质、DHA和硒，有助于增强免疫力和促进儿童大脑发育。', 'https://media.istockphoto.com/id/155606572/zh/%E7%85%A7%E7%89%87/two-full-sea-bass-fish-on-ice-with-lemon-garnish.jpg?s=612x612&w=0&k=20&c=qd-0hRw9UFqWoRr6SuMjS5waRzJKNBJdXjIXzIsUdA8=', '水产');

-- 蔬菜类
INSERT INTO foods (name, calories, protein, carbohydrates, fat, vitamin_c, dietary_fiber, unit, description, image_url, category) VALUES 
('西兰花', 34, 2.8, 7, 0.4, 89.2, 2.6, '100g', '富含维生素C和膳食纤维，具有抗氧化作用。', 'https://media.istockphoto.com/id/518951178/zh/%E7%85%A7%E7%89%87/fresh-raw-green-broccoli-in-bowl.jpg?s=612x612&w=0&k=20&c=J0ZKY7IgBhaJ1nK2KIys8qIYnn_Nx3K6rQE1U9qPjOM=', '蔬菜'),
('菠菜', 23, 2.9, 3.6, 0.4, 32.3, 2.2, '100g', '含有丰富的铁质和叶酸，对预防贫血有帮助。', 'https://images.unsplash.com/photo-1576045057995-568f588f82fb?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80', '蔬菜'),
('西红柿', 18, 0.9, 3.9, 0.2, 19.1, 1.2, '100g', '富含番茄红素，具有抗氧化作用。可生食或烹饪，是预防心血管疾病的健康食材。', 'https://images.unsplash.com/photo-1561136594-7f68413baa99?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80', '蔬菜'),
('黄瓜', 15, 0.6, 3.6, 0.2, 9.0, 0.5, '100g', '水分含量高，热量低，富含维生素K。具有清热解暑、美容养颜的功效。', 'https://media.istockphoto.com/id/492532141/zh/%E7%85%A7%E7%89%87/fresh-cucumber-on-the-wooden-table.jpg?s=612x612&w=0&k=20&c=QkwHaz44-NVedrPV6qMR9no97z1Ymfj_IlnTc2J3pw4=', '蔬菜'),
('生菜', 15, 1.4, 2.9, 0.2, 9.2, 1.3, '100g', '含有丰富的叶绿素和维生素K，热量低，适合减重人士。可做沙拉，补充膳食纤维。', 'https://media.istockphoto.com/id/186872136/zh/%E7%85%A7%E7%89%87/romaine-lettuce-leaf.jpg?s=612x612&w=0&k=20&c=jI2xUVRWUq1NoSPxiPyT_GSYKQsDICbop3tG1Ul6xHg=', '蔬菜'),
('卷心菜', 23, 1.4, 4.3, 0.2, 36.6, 2.5, '100g', '富含维生素C和K，膳食纤维含量高。有助于促进消化，增强免疫力。可炒食或腌制。', 'https://media.istockphoto.com/id/477419224/zh/%E7%85%A7%E7%89%87/fresh-cabbage-cross-section-with-water-drops.jpg?s=612x612&w=0&k=20&c=UKaMrVZRwfHfcsDi7-ShuuwPhDz1hg2qz3ciU8hTKQ0=', '蔬菜'),
('白菜', 17, 1.5, 3.1, 0.1, 31.0, 1.5, '100g', '低热量高水分蔬菜，富含维生素C和钙质。清热解毒，润肠通便，是冬季养生佳品。', 'https://media.istockphoto.com/id/844704018/zh/%E7%85%A7%E7%89%87/%E5%8E%9F%E6%96%99%E7%B6%A0%E8%89%B2%E6%9C%89%E6%A9%9F%E6%8D%B2%E5%BF%83%E8%8F%9C.jpg?s=612x612&w=0&k=20&c=oCbYrVogbSgObltgQjfbvJQc71_RlGDP7ckW8TlmMlM=', '蔬菜'),
('辣椒', 31, 1.9, 7.2, 0.2, 144.0, 1.5, '100g', '富含维生素C和辣椒素，有助于促进新陈代谢和脂肪燃烧。具有开胃消食、驱寒暖身的功效。', 'https://media.istockphoto.com/id/529561697/zh/%E7%85%A7%E7%89%87/peppers-1.jpg?s=612x612&w=0&k=20&c=19coW5npIgwCFppfcpb3CD4O4YgcpK44njxAJJkgfyk=', '蔬菜');

-- 水果类
INSERT INTO foods (name, calories, protein, carbohydrates, fat, vitamin_c, dietary_fiber, unit, description, image_url, category) VALUES 
('苹果', 52, 0.3, 13.8, 0.2, 4.6, 2.4, '100g', '富含膳食纤维和果胶，有助于肠道健康。', 'https://images.unsplash.com/photo-1560806887-1e4cd0b6cbd6?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80', '水果'),
('香蕉', 89, 1.1, 22.8, 0.3, 8.7, 2.6, '100g', '富含钾和维生素B6，可以补充能量和电解质。', 'https://images.unsplash.com/photo-1571771894821-ce9b6c11b08e?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80', '水果'),
('西瓜', 30, 0.6, 7.6, 0.2, 8.1, 0.4, '100g', '水分含量高，富含茶氨酸和瓜氨酸，具有利尿消肿的功效。夏季解暑佳品，但不宜过量食用。', 'https://images.unsplash.com/photo-1589984662646-e7b2e4962f18?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80', '水果'),
('火龙果', 60, 1.2, 13.3, 0.4, 20.5, 1.8, '100g', '含有丰富的维生素C和水溶性膳食纤维，有助于美容养颜和促进肠道健康。适合作为夜间加餐。', 'https://images.pexels.com/photos/2907428/pexels-photo-2907428.jpeg', '水果'),
('橙子', 47, 0.9, 11.8, 0.1, 53.2, 2.4, '100g', '维生素C含量丰富，有助于增强免疫力。', 'https://images.unsplash.com/photo-1582979512210-99b6a53386f9?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80', '水果'),
('猕猴桃', 61, 1.1, 14.7, 0.5, 62.0, 3.0, '100g', '维生素C含量极高，并含有丰富的膳食纤维和钾。有助于提高免疫力，改善消化系统功能。', 'https://images.unsplash.com/photo-1585059895524-72359e06133a?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80', '水果'),
('蓝莓', 57, 0.7, 14.5, 0.3, 9.7, 2.4, '100g', '超级水果，富含花青素和抗氧化物质。有助于保护视力、延缓衰老，促进大脑健康。', 'https://images.unsplash.com/photo-1498557850523-fd3d118b962e?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80', '水果'),
('牛油果', 160, 2.0, 8.5, 14.7, 10.0, 6.7, '100g', '营养密度极高的水果，富含健康脂肪和多种维生素。有助于降低胆固醇、保护心血管，适合做沙拉或果昔。', 'https://media.istockphoto.com/id/544809990/zh/%E7%85%A7%E7%89%87/toast-with-avocado-and-cress.jpg?s=612x612&w=0&k=20&c=YsCdQQNArKIXqO39mg0EmpGsllpPW0y06zciQrGl5KI=', '水果');

-- 乳制品
INSERT INTO foods (name, calories, protein, carbohydrates, fat, vitamin_c, dietary_fiber, unit, description, image_url, category) VALUES 
('全脂牛奶', 64, 3.2, 4.8, 3.6, 0, 0, '100ml', '钙质和蛋白质的良好来源，适合各年龄段人群。', 'https://images.unsplash.com/photo-1550583724-b2692b85b150?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80', '乳制品'),
('酸奶', 61, 3.5, 4.7, 3.3, 0, 0, '100g', '含有益生菌，有助于肠道健康，适合作为早餐或加餐。', 'https://images.unsplash.com/photo-1488477181946-6428a0291777?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80', '乳制品');

-- 豆制品
INSERT INTO foods (name, calories, protein, carbohydrates, fat, vitamin_c, dietary_fiber, unit, description, image_url, category) VALUES 
('豆腐', 76, 8.1, 1.9, 4.2, 0, 0.4, '100g', '植物蛋白质的重要来源，钙含量丰富，适合素食者。', 'https://images.pexels.com/photos/4518586/pexels-photo-4518586.jpeg', '豆制品'),
('豆浆', 31, 2.4, 1.9, 1.4, 0, 1.1, '100ml', '优质植物蛋白饮品，富含大豆异黄酮和卵磷脂。有助于降低胆固醇，适合早餐饮用。', 'https://media.istockphoto.com/id/465956984/zh/%E7%85%A7%E7%89%87/soy-beans-on-a-wooden-table-with-a-glass-of-milk-on-the-side.jpg?s=612x612&w=0&k=20&c=8FibU-IdxTAxbLaW_bihFd9aGDKJXvQzxaWkszp-6M0=', '豆制品');

-- 坚果类
INSERT INTO foods (name, calories, protein, carbohydrates, fat, vitamin_c, dietary_fiber, unit, description, image_url, category) VALUES 
('杏仁', 579, 21.2, 21.7, 49.9, 0, 12.5, '100g', '富含维生素E和健康脂肪，但热量较高，建议适量食用。', 'https://images.unsplash.com/photo-1508061253366-f7da158b6d46?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80', '坚果'),
('核桃', 647, 15.2, 13.7, 58.8, 0, 6.7, '100g', '富含omega-3脂肪酸和多种微量元素，有助于大脑健康。建议每天食用适量，促进心血管健康。', 'https://media.istockphoto.com/id/481114288/zh/%E7%85%A7%E7%89%87/walnuts-on-wooden-table.jpg?s=612x612&w=0&k=20&c=fdXvqmAOp2voeUIsvj9GR8vPCLEJgfjwqjwO_9W8-H4=', '坚果'),
('腰果', 596, 17.3, 30.2, 41.5, 0, 3.3, '100g', '口感香脆，富含蛋白质和矿物质。含有丰富的铜和镁，有助于骨骼健康和能量代谢。', 'https://media.istockphoto.com/id/1406776169/zh/%E7%85%A7%E7%89%87/salted-cashewnut-served-in-a-bowl-isolated-on-napkin-side-view-of-nuts-on-grey-background.jpg?s=612x612&w=0&k=20&c=Auf4udC1fCIjq6R0XSJi2jtlp-rHomt2MBvw3DJxmWo=', '坚果'),
('开心果', 562, 20.2, 27.2, 45.3, 0, 10.3, '100g', '营养丰富的坚果，富含蛋白质、膳食纤维和抗氧化物质。有助于控制体重、保护心血管健康。', 'https://media.istockphoto.com/id/1400237358/zh/%E7%85%A7%E7%89%87/pistachios-in-wooden-bowl-isolated-on-a-wooden-background.jpg?s=612x612&w=0&k=20&c=8BuN0IcxOPZSCpXk_6yvAmkG2sUnpDwo6HaF64rjcps=', '坚果');

-- 调味品
INSERT INTO foods (name, calories, protein, carbohydrates, fat, vitamin_c, dietary_fiber, unit, description, image_url, category) VALUES 
('橄榄油', 884, 0, 0, 100, 0, 0, '100ml', '富含单不饱和脂肪酸，有助于心血管健康，建议适量使用。', 'https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80', '调味品'),
('蜂蜜', 304, 0.3, 82.4, 0, 0.5, 0.2, '100g', '天然甜味剂，含有多种矿物质和酶，但糖分较高，建议少量使用。', 'https://media.istockphoto.com/id/598241944/zh/%E7%85%A7%E7%89%87/honey-in-jar-and-bunch-of-dry-lavender.jpg?s=612x612&w=0&k=20&c=GTHA3kyQhFEBQfnv0IbPiXQnojKQgmXWAXOKcFlakPw=', '调味品');
