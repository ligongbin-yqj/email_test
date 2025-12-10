Config config = new Config();
config.useSingleServer().setAddress("redis://127.0.0.1:6379").setTimeout(5000); // 设置超时时间为5000毫秒