/*
package org.jeecg.modules.demo.reportInfo.excel.converter;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import java.text.SimpleDateFormat;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;

public class CustomDateConverter implements Converter<Date> {

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM d, yyyy h:mm:ss a z", Locale.ENGLISH );

    @Override
    public Class<Date> supportJavaTypeKey() {
        return Date.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public Date convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) {
        String stringValue = cellData.getStringValue();
        try {
            // 直接解析 Excel 中的字符串值为 Date
            ZonedDateTime zonedDateTime = ZonedDateTime.parse(stringValue, formatter);
            Date date = Date.from(zonedDateTime.toInstant());
            return date;
        } catch (Exception e) {
            throw new RuntimeException("日期解析失败：" + stringValue, e);
        }
    }

    @Override
    public WriteCellData<?> convertToExcelData(Date value, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) {
        String formattedDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(value);
        return new WriteCellData<>(formattedDate);
    }
}*/
