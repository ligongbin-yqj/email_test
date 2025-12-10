import com.alibaba.fastjson.JSONObject;

public class CategoryLabelServiceImpl {

    public JSONObject checkFeishu(String jsonInput) {
        // Check if input is not null or empty
        if (jsonInput == null || jsonInput.trim().isEmpty()) {
            throw new IllegalArgumentException("JSON input is required");
        }

        try {
            JSONObject jsonObject = JSONObject.parseObject(jsonInput);
            if (jsonObject.containsKey("challenge")) {
                return jsonObject.getJSONObject("challenge");
            } else {
                throw new IllegalArgumentException("'challenge' key not found in the provided JSON");
            }
        } catch (com.alibaba.fastjson.JSONException e) {
            throw new IllegalArgumentException("Invalid JSON format: " + e.getMessage(), e);
        }
    }

}