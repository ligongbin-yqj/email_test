        } catch (ApiException e) {
            // 打印 ApiException 的详细信息
            System.err.println("SP-API Error Code: " + e.getCode());
            System.err.println("SP-API Response Body: " + e.getResponseBody());
            e.printStackTrace();
            throw new RuntimeException("Amazon SP-API Error: " + e.getMessage(), e);
        }