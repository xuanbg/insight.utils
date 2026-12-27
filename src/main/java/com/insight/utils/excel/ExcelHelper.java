package com.insight.utils.excel;

import com.insight.utils.DateTime;
import com.insight.utils.Util;
import com.insight.utils.pojo.base.BusinessException;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import static com.insight.utils.excel.ColumnName.Policy.Ignorable;
import static com.insight.utils.excel.ColumnName.Policy.Required;

/**
 * @author 宣炳刚
 * @date 2017/11/8
 * @remark 通用Excel导入/导出帮助类
 */
public class ExcelHelper {

    /**
     * 日期格式
     */
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 工作簿
     */
    private final Workbook workbook;

    /**
     * 文件扩展名
     */
    private String suffix;

    /**
     * 当前Sheet列标题
     */
    private List<String> title;

    /**
     * 类型成员字段信息集合
     */
    private List<FieldInfo> fieldInfos;

    /**
     * 导出字段信息集合
     */
    private List<FieldInfo> exportFields;

    /**
     * 构造方法,用于导出2007版本Excel文件
     */
    public ExcelHelper() {
        this(ExcelVer.XLSX);
    }

    /**
     * 构造方法,用于导出Excel文件
     *
     * @param ver Excel文件版本
     */
    public ExcelHelper(ExcelVer ver) {
        if (ver == null) {
            throw new BusinessException("Excel文件版本不能为空");
        }

        switch (ver) {
            case XLS -> {
                workbook = new HSSFWorkbook();
                suffix = ".xls";
            }
            case XLSX -> {
                workbook = new XSSFWorkbook();
                suffix = ".xlsx";
            }
            default -> workbook = null;
        }
    }

    /**
     * 构造方法,用于从文件导入数据
     *
     * @param file 输入Excel文件(.xls|.xlsx)的路径
     */
    public ExcelHelper(String file) throws IOException {
        try (var stream = Files.newInputStream(Paths.get(file))) {
            workbook = WorkbookFactory.create(stream);
        }

        suffix = workbook instanceof HSSFWorkbook ? ".xls" : ".xlsx";
    }

    /**
     * 构造方法,用于从文件导入数据
     *
     * @param data 输入字节流
     */
    public ExcelHelper(byte[] data) throws IOException {
        try (var stream = new ByteArrayInputStream(data)) {
            workbook = WorkbookFactory.create(stream);
        }

        suffix = workbook instanceof HSSFWorkbook ? ".xls" : ".xlsx";
    }

    /**
     * 构造方法,用于从文件流导入数据
     *
     * @param stream 文件流
     */
    public ExcelHelper(InputStream stream) throws IOException {
        workbook = WorkbookFactory.create(stream);
        suffix = workbook instanceof HSSFWorkbook ? ".xls" : ".xlsx";
    }

    /**
     * 指定位置的Sheet是否存在
     *
     * @param sheetIndex Sheet位置
     * @return Sheet是否存在
     */
    public Boolean sheetIsExist(int sheetIndex) {
        if (sheetIndex < 0 || sheetIndex >= workbook.getNumberOfSheets()) {
            return false;
        }

        return workbook.getSheetAt(sheetIndex) != null;
    }

    /**
     * 指定名称的Sheet是否存在
     *
     * @param sheetName Sheet名称
     * @return Sheet是否存在
     */
    public Boolean sheetIsExist(String sheetName) {
        return workbook.getSheet(sheetName) != null;
    }

    /**
     * 校验指定位置的Sheet是否包含关键列
     *
     * @param sheetIndex Sheet位置
     * @param keys       关键列名称(英文逗号分隔)
     * @return 是否通过校验
     */
    public Boolean verifyColumns(int sheetIndex, String keys) {
        if (!sheetIsExist(sheetIndex)) {
            return false;
        }

        var sheetName = workbook.getSheetName(sheetIndex);
        return verifyColumns(sheetName, keys);
    }

    /**
     * 校验指定名称的Sheet是否包含关键列
     *
     * @param sheetName Sheet名称
     * @param keys      关键列名称(英文逗号分隔)
     * @return 是否通过校验
     */
    public Boolean verifyColumns(String sheetName, String keys) {
        if (keys == null || keys.isEmpty()) {
            return true;
        }

        var sheet = workbook.getSheet(sheetName);
        if (sheet == null) {
            return false;
        }

        // 读取标题
        initTitel(sheet);
        if (title.isEmpty()) {
            return false;
        }

        // 读取关键列到集合并取标题集合的差集
        List<String> list = new ArrayList<>(Arrays.asList(keys.split(",")));
        list.removeAll(title);

        return list.isEmpty();
    }

    /**
     * 校验指定位置的Sheet是否包含关键列
     *
     * @param sheetIndex Sheet位置
     * @param type       类型
     * @return 是否通过校验
     */
    public Boolean verifyColumns(int sheetIndex, Class<?> type) {
        if (!sheetIsExist(sheetIndex)) {
            return false;
        }

        var sheetName = workbook.getSheetName(sheetIndex);
        return verifyColumns(sheetName, type);
    }

    /**
     * 校验指定名称的Sheet是否包含关键列
     *
     * @param sheetName Sheet名称
     * @param type      类型
     * @return 是否通过校验
     */
    public Boolean verifyColumns(String sheetName, Class<?> type) {
        var sheet = workbook.getSheet(sheetName);
        if (sheet == null || type == null) {
            return false;
        }

        // 读取标题
        initTitel(sheet);
        if (title.isEmpty()) {
            return false;
        }

        // 读取关键列到集合并取标题集合的差集
        List<String> list = new ArrayList<>();
        getAllFields(type).forEach(i -> {
            if (i.isAnnotationPresent(ColumnName.class)) {
                var policy = i.getAnnotation(ColumnName.class).polic();
                if (policy.equals(Required)) {
                    list.add(i.getAnnotation(ColumnName.class).value());
                }
            }
        });

        list.removeAll(title);
        return list.isEmpty();
    }

    /**
     * 导出工作簿到Excel文件
     *
     * @param dir      文件路径
     * @param fileName 输出Excel文件(.xls|.xlsx)的文件名
     * @return 文件名
     */
    public String exportFile(String dir, String fileName) throws IOException {
        if (Util.isEmpty(fileName)) {
            throw new BusinessException("文件名不可为空");
        }

        if (workbook == null) {
            throw new BusinessException("工作簿不存在");
        }

        if (dir == null || dir.isEmpty()) {
            throw new BusinessException("目录名不可为空");
        }

        var file = new File(dir);
        if (!file.exists() && !file.mkdirs()) {
            throw new BusinessException("目录创建失败: " + dir);
        }

        if (!file.isDirectory()) {
            throw new BusinessException("目标路径不是目录: " + dir);
        }

        var path = dir + "/" + fileName + suffix;
        try (var stream = Files.newOutputStream(Paths.get(path))) {
            workbook.write(stream);
        }

        return path;
    }

    /**
     * 使用指定的数据集生成Sheet并导出工作簿到Excel文件
     *
     * @param path 文件路径
     * @param file 输出Excel文件(.xls|.xlsx)的文件名
     * @param list 输入数据集合
     * @param <T>  泛型参数
     * @return 文件名
     */
    public <T> String exportFile(String path, String file, List<T> list) throws Exception {
        return exportFile(path, file, list, null);
    }

    /**
     * 使用指定的数据集生成指定名称的Sheet并导出工作簿到Excel文件
     *
     * @param path      文件路径
     * @param file      输出Excel文件(.xls|.xlsx)的文件名
     * @param list      输入数据集合
     * @param sheetName Sheet名称
     * @param <T>       泛型参数
     * @return 文件名
     */
    public <T> String exportFile(String path, String file, List<T> list, String sheetName) throws Exception {
        createSheet(list, sheetName);
        return exportFile(path, file);
    }

    /**
     * 导出工作簿到数据流
     *
     * @return 文件路径
     */
    public ByteArrayOutputStream exportStream() throws IOException {
        var stream = new ByteArrayOutputStream();
        if (workbook != null) {
            workbook.write(stream);
        }

        return stream;
    }

    /**
     * 使用指定的数据集生成Sheet并导出工作簿到数据流
     *
     * @param list 输入数据集合
     * @param <T>  泛型参数
     * @return 文件流
     */
    public <T> OutputStream exportStream(List<T> list) throws Exception {
        return exportStream(list, null);
    }

    /**
     * 使用指定的数据集生成指定名称的Sheet并导出工作簿到数据流
     *
     * @param list      输入数据集合
     * @param <T>       泛型参数
     * @param sheetName Sheet名称
     * @return 文件流
     */
    public <T> OutputStream exportStream(List<T> list, String sheetName) throws Exception {
        createSheet(list, sheetName);
        return exportStream();
    }

    /**
     * 导入Excel文件中第一个Sheet的数据到指定类型的集合
     *
     * @param type 集合类型
     * @param <T>  泛型参数
     * @return 指定类型的集合
     */
    public <T> List<T> importSheet(Class<T> type) throws Exception {
        return importSheet(0, type);
    }

    /**
     * 导入Excel文件中指定位置的Sheet的数据到指定类型的集合
     *
     * @param sheetIndex Sheet位置
     * @param type       集合类型
     * @param <T>        泛型参数
     * @return 指定类型的集合
     */
    public <T> List<T> importSheet(int sheetIndex, Class<T> type) throws Exception {
        if (!sheetIsExist(sheetIndex)) {
            return List.of();
        }

        var name = workbook.getSheetName(sheetIndex);
        return importSheet(name, type);
    }

    /**
     * 导入Excel文件中指定名称的Sheet的数据到指定类型的集合
     *
     * @param sheetName Sheet名称
     * @param type      集合类型
     * @param <T>       泛型参数
     * @return 指定类型的集合
     */
    public <T> List<T> importSheet(String sheetName, Class<T> type) throws Exception {
        var sheet = workbook.getSheet(sheetName);
        return toList(sheet, type);
    }

    /**
     * 创建一个用于导入数据且指定Sheet名称的模板
     *
     * @param type 集合类型
     * @param <T>  泛型参数
     */
    public <T> void createTemplate(Class<T> type) {
        createTemplate(null, type);
    }

    /**
     * 创建一个用于导入数据且指定Sheet名称的模板
     *
     * @param sheetName Sheet名称
     * @param type      集合类型
     * @param <T>       泛型参数
     */
    public <T> void createTemplate(String sheetName, Class<T> type) {
        if (workbook == null) {
            return;
        }

        createTitel(sheetName, type);
    }

    /**
     * 使用输入的数据集在工作簿中创建一个Sheet
     *
     * @param list 输入数据集合
     * @param <T>  泛型参数
     */
    public <T> void createSheet(List<T> list) throws Exception {
        createSheet(list, null);
    }

    /**
     * 使用输入的数据集在工作簿中创建一个指定名称的Sheet
     *
     * @param list      输入数据集合
     * @param sheetName Sheet名称
     * @param <T>       泛型参数
     */
    public <T> void createSheet(List<T> list, String sheetName) throws Exception {
        if (workbook == null || list == null || list.isEmpty()) {
            return;
        }

        var first = list.stream().filter(Objects::nonNull).findFirst().orElse(null);
        if (first == null) {
            return;
        }

        // 创建Sheet并生成标题行
        var type = first.getClass();
        var sheet = createTitel(sheetName, type);

        // 根据字段类型设置单元格格式并生成数据
        for (var i = 0; i < list.size(); i++) {
            var row = sheet.createRow(i + 1);
            var item = list.get(i);
            if (item == null) {
                continue;
            }

            writeRow(row, item, type);
        }
    }

    /**
     * 创建指定名称的Sheet并生成标题行
     *
     * @param sheetName Sheet名称
     * @param type      集合类型
     * @return Sheet
     */
    private Sheet createTitel(String sheetName, Class<?> type) {
        initFieldsInfo(type);
        if (sheetName == null || sheetName.isEmpty()) {
            sheetName = "Sheet" + (workbook.getNumberOfSheets() + 1);
        }

        var sheet = workbook.createSheet(sheetName);
        var row = sheet.createRow(0);
        for (var i = 0; i < exportFields.size(); i++) {
            var info = exportFields.get(i);

            var cell = row.createCell(i, CellType.STRING);
            var columnName = info.getColumnName();
            cell.setCellValue(columnName == null ? info.getFiledName() : columnName);
        }

        return sheet;
    }

    /**
     * 写入数据对象字段值到行数据
     *
     * @param row  行数据
     * @param item 指定类型的数据对象
     * @param type 指定的类型
     * @param <T>  类型参数
     */
    private <T> void writeRow(Row row, T item, Class<?> type) throws NoSuchFieldException, IllegalAccessException {
        for (var i = 0; i < exportFields.size(); i++) {
            var info = exportFields.get(i);
            var cellType = getCellType(info.getTypeName());
            var cell = row.createCell(i, cellType);

            var field = findField(type, info.getFiledName());
            field.setAccessible(true);
            var value = field.get(item);
            if (value == null) {
                continue;
            }

            var val = value.toString();
            switch (cellType) {
                case NUMERIC -> cell.setCellValue(Double.parseDouble(val));
                case BOOLEAN -> cell.setCellValue(Boolean.parseBoolean(val));
                default -> {
                    switch (info.getTypeName()) {
                        case "Date":
                            var format = new SimpleDateFormat(info.getDateFormat());
                            cell.setCellValue(format.format(value));
                            break;
                        case "LocalDate":
                            var f1 = DateTimeFormatter.ofPattern(info.getDateFormat());
                            var date = (LocalDate) value;
                            cell.setCellValue(date.format(f1));
                            break;
                        case "LocalTime":
                            var f3 = DateTimeFormatter.ofPattern(info.getDateFormat());
                            var lt = (LocalTime) value;
                            cell.setCellValue(lt.format(f3));
                            break;
                        case "LocalDateTime":
                            var f2 = DateTimeFormatter.ofPattern(info.getDateFormat());
                            var time = (LocalDateTime) value;
                            cell.setCellValue(time.format(f2));
                            break;
                        default:
                            cell.setCellValue(val);
                            break;
                    }
                }
            }
        }
    }

    /**
     * 根据字段类型获取对应的单元格格式
     *
     * @param type 字段类型
     * @return 单元格格式
     */
    private CellType getCellType(String type) {
        return switch (type) {
            case "int", "Integer", "long", "Long", "short", "Short", "byte", "Byte", "double", "Double", "float",
                 "Float", "BigDecimal" -> CellType.NUMERIC;
            case "boolean", "Boolean" -> CellType.BOOLEAN;
            default -> CellType.STRING;
        };
    }

    /**
     * 从Sheet导入数据到集合
     *
     * @param sheet Sheet
     * @param type  集合类型
     * @param <T>   泛型参数
     * @return 指定类型的集合
     */
    private <T> List<T> toList(Sheet sheet, Class<T> type) throws Exception {
        if (sheet == null || type == null) {
            return List.of();
        }

        // 初始化字段信息字典和标题字典
        List<T> table = new ArrayList<>();
        initFieldsInfo(type);
        initTitel(sheet);

        // 如标题为空,则返回一个空集合
        if (title.isEmpty()) {
            return table;
        }

        // 从第二行开始读取正文内容(第一行为标题行)
        for (var i = 1; i <= sheet.getLastRowNum(); i++) {
            var row = sheet.getRow(i);
            var item = readRow(row, type);
            if (item != null) {
                table.add(item);
            }
        }

        return table;
    }

    /**
     * 读取输入Row的数据到指定类型的对象实体
     *
     * @param row 输入的行数据
     * @return 指定类型的对象实体
     */
    private <T> T readRow(Row row, Class<T> type) throws Exception {
        if (row == null) {
            return null;
        }

        // 顺序读取行内的每个单元格的数据并赋值给对应的字段
        var item = type.getDeclaredConstructor().newInstance();
        Integer nullCount = 0;
        for (var i = 0; i < title.size(); i++) {
            var colName = title.get(i);

            // 如当前单元格所在列未在指定类型中定义,则跳过该单元格
            var optional = fieldInfos.stream().filter(f -> colName.equals(f.getColumnName()) || colName.equals(f.getFiledName())).findFirst();
            if (optional.isEmpty()) {
                nullCount++;
                continue;
            }

            // 选择单元格对应字段并初始化
            var info = optional.get();
            var field = findField(type, info.getFiledName());
            field.setAccessible(true);

            // 读取单元格数据,给字段赋值
            var cell = row.getCell(i);
            var value = readCell(cell, field.getType());
            if (value == null) {
                nullCount++;
            }

            setFieldValue(field, item, value);
        }

        return nullCount.equals(title.size()) ? null : item;
    }

    /**
     * 读取单元格数据
     *
     * @param cell      单元格
     * @param fieldType 对应字段数据类型
     * @return 单元格数据
     */
    private Object readCell(Cell cell, Class<?> fieldType) {
        if (cell == null) {
            return null;
        }

        // 枚举按文本读取
        if (fieldType.isEnum()) {
            var text = new DataFormatter().formatCellValue(cell).trim();
            if (text.isEmpty()) {
                return null;
            }

            try {
                @SuppressWarnings({"unchecked", "rawtypes"})
                Object value = Enum.valueOf((Class) fieldType, text);
                return value;
            } catch (IllegalArgumentException e) {
                return null;
            }
        }

        var type = fieldType.getSimpleName();
        switch (cell.getCellType()) {
            case STRING -> {
                var value = cell.getStringCellValue();
                switch (type) {
                    case "Date", "LocalDate", "LocalDateTime", "LocalTime" -> {
                        return parseDateValue(value, type);
                    }
                    case "boolean", "Boolean" -> {
                        return Boolean.valueOf(value);
                    }
                    case "String" -> {
                        return value;
                    }
                    default -> {
                        double val;
                        try {
                            val = Double.parseDouble(value);
                        } catch (Exception ex) {
                            return null;
                        }
                        return numberFormat(val, type);
                    }
                }
            }
            case NUMERIC -> {
                if (isDateType(type)) {
                    return readDateCell(cell, type);
                }

                return numberFormat(cell.getNumericCellValue(), type);
            }
            case FORMULA -> {
                var resultType = cell.getCachedFormulaResultType();
                if (isDateType(type)) {
                    return resultType == CellType.STRING
                            ? parseDateValue(cell.getStringCellValue(), type)
                            : readDateCell(cell, type);
                }

                return switch (resultType) {
                    case BOOLEAN -> cell.getBooleanCellValue();
                    case STRING -> cell.getStringCellValue();
                    case NUMERIC -> numberFormat(cell.getNumericCellValue(), type);
                    default -> null;
                };
            }
            case BOOLEAN -> {
                return cell.getBooleanCellValue();
            }
            default -> {
                return null;
            }
        }
    }

    /**
     * 判断类型是否为日期类型
     *
     * @param type 类型
     * @return 是否为日期类型
     */
    private static boolean isDateType(String type) {
        return "Date".equals(type) || "LocalDate".equals(type) || "LocalDateTime".equals(type) || "LocalTime".equals(type);
    }

    /**
     * 解析日期值
     *
     * @param value 输入值
     * @param type  类型
     * @return 日期值
     */
    private Object parseDateValue(String value, String type) {
        return switch (type) {
            case "Date" -> Date.from(DateTime.autoParseDateTime(value)
                    .atZone(ZoneId.systemDefault()).toInstant());
            case "LocalDate" -> DateTime.autoParseDate(value);
            case "LocalTime" -> LocalTime.parse(value.trim());
            default -> DateTime.autoParseDateTime(value);
        };
    }

    /**
     * 读取日期单元格数据
     *
     * @param cell 单元格
     * @param type 类型
     * @return 日期值
     */
    private Object readDateCell(Cell cell, String type) {
        var date = cell.getDateCellValue();
        if (date == null) {
            return null;
        }

        return switch (type) {
            case "Date" -> date;
            case "LocalDate" -> date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            case "LocalTime" -> date.toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
            default -> date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        };
    }

    /**
     * 设置字段的值
     *
     * @param field 字段
     * @param item  指定类型的数据对象
     * @param value 值
     * @param <T>   类型参数
     */
    private <T> void setFieldValue(Field field, T item, Object value) throws IllegalAccessException {
        if (value == null) {
            return;
        }

        if (field.getType().isInstance(value)) {
            field.set(item, value);
            return;
        }

        var val = value.toString().trim();
        switch (field.getType().getSimpleName()) {
            case "long" -> field.setLong(item, Long.parseLong(val));
            case "int" -> field.setInt(item, Integer.parseInt(val));
            case "short" -> field.setShort(item, Short.parseShort(val));
            case "byte" -> field.setByte(item, Byte.parseByte(val));
            case "double" -> field.setDouble(item, Double.parseDouble(val));
            case "float" -> field.setFloat(item, Float.parseFloat(val));
            case "boolean" -> field.setBoolean(item, Boolean.parseBoolean(val));
            case "Long" -> field.set(item, Long.valueOf(val));
            case "Integer" -> field.set(item, Integer.valueOf(val));
            case "Short" -> field.set(item, Short.valueOf(val));
            case "Byte" -> field.set(item, Byte.valueOf(val));
            case "Double" -> field.set(item, Double.valueOf(val));
            case "Float" -> field.set(item, Float.valueOf(val));
            case "Boolean" -> field.set(item, Boolean.valueOf(val));
            case "BigDecimal" -> field.set(item, new BigDecimal(val));
            case "Date" -> field.set(item, Date.from(DateTime.autoParseDateTime(val)
                    .atZone(ZoneId.systemDefault()).toInstant()));
            case "LocalDate" -> field.set(item, DateTime.autoParseDate(val));
            case "LocalTime" -> field.set(item, LocalTime.parse(val));
            case "LocalDateTime" -> field.set(item, DateTime.autoParseDateTime(val));
            case "String" -> field.set(item, val);
            default -> field.set(item, value);
        }
    }

    /**
     * 根据类型格式化数字
     *
     * @param value 输入数值
     * @param type  类型
     * @return 格式化的数字字符串
     */
    private String numberFormat(Double value, String type) {
        if (value == null) {
            return null;
        }

        return switch (type) {
            case "int", "Integer", "long", "Long", "short", "Short", "byte", "Byte" ->
                    BigDecimal.valueOf(value).setScale(0, RoundingMode.HALF_UP).toPlainString();
            case "boolean", "Boolean" -> String.valueOf(value != 0);
            case "double", "Double", "float", "Float", "BigDecimal", "String" ->
                    BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
            default -> null;
        };
    }

    /**
     * 读取标题,生成标题和对应的数据类型的字典
     *
     * @param sheet 数据表
     */
    private void initTitel(Sheet sheet) {
        title = new ArrayList<>();
        var row = sheet.getRow(0);
        if (row == null) {
            return;
        }

        var formatter = new DataFormatter();
        for (var i = 0; i < row.getLastCellNum(); i++) {
            var cell = row.getCell(i);
            title.add(cell == null ? "" : formatter.formatCellValue(cell));
        }
    }

    /**
     * 生成指定类型对应的字段信息集合
     *
     * @param type 指定的类型
     */
    private void initFieldsInfo(Class<?> type) {
        fieldInfos = new ArrayList<>();
        for (var field : getAllFields(type)) {
            if (field.isSynthetic() || Modifier.isStatic(field.getModifiers())) {
                continue;
            }

            var typeName = field.getType().getSimpleName();
            var info = new FieldInfo();
            info.setFiledName(field.getName());
            info.setTypeName(typeName);
            info.setDateFormat(switch (typeName) {
                case "LocalDate" -> "yyyy-MM-dd";
                case "LocalTime" -> "HH:mm:ss";
                case "Date", "LocalDateTime" -> "yyyy-MM-dd HH:mm:ss";
                default -> null;
            });

            // 如读取到列名自定义注解
            if (field.isAnnotationPresent(ColumnName.class)) {
                var annotation = field.getAnnotation(ColumnName.class);
                if (info.getDateFormat() != null) {
                    info.setDateFormat(annotation.dateFormat());
                }

                info.setColumnName(annotation.value());
                info.setColumnPolicy(annotation.polic());
            }

            fieldInfos.add(info);
        }

        exportFields = fieldInfos.stream().filter(i -> !Ignorable.equals(i.getColumnPolicy())).collect(Collectors.toList());
    }

    /**
     * 获取所有字段
     *
     * @param type 类型
     * @return 字段集合
     */
    private static List<Field> getAllFields(Class<?> type) {
        List<Field> fields = new ArrayList<>();
        for (var c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            Collections.addAll(fields, c.getDeclaredFields());
        }

        return fields;
    }

    /**
     * 查找字段
     *
     * @param type 类型
     * @param name 字段名
     * @return 字段
     * @throws NoSuchFieldException 如果未找到字段
     */
    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        for (var c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // 继续向父类查找
            }
        }
        throw new NoSuchFieldException(name);
    }
}
