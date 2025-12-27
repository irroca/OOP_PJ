package com.recruitment.util;

/**
 * 控制台UI工具类
 * 提供美化的控制台输出功能
 */
public class ConsoleUI {

    // ANSI颜色代码（Windows 10+ 支持）
    public static final String RESET = "\u001B[0m";
    
    /**
     * 计算字符串的显示宽度
     * 中文/全角字符占2个宽度，ASCII字符占1个宽度
     */
    public static int getDisplayWidth(String text) {
        if (text == null) return 0;
        int width = 0;
        for (char c : text.toCharArray()) {
            // CJK字符范围（中日韩统一表意文字）及全角字符
            if (c >= 0x4E00 && c <= 0x9FFF      // CJK基本区
                || c >= 0x3400 && c <= 0x4DBF   // CJK扩展A
                || c >= 0xF900 && c <= 0xFAFF   // CJK兼容
                || c >= 0xFF00 && c <= 0xFFEF   // 全角字符
                || c >= 0x3000 && c <= 0x303F   // CJK标点
                || c >= 0x2E80 && c <= 0x2EFF   // CJK部首补充
                || c >= 0x2F00 && c <= 0x2FDF   // 康熙部首
                || c >= 0x31C0 && c <= 0x31EF   // CJK笔画
                || c >= 0xFE30 && c <= 0xFE4F   // CJK兼容形式
                || c >= 0x20000 && c <= 0x2A6DF // CJK扩展B
            ) {
                width += 2;
            } else {
                width += 1;
            }
        }
        return width;
    }
    
    /**
     * 根据显示宽度生成空格填充
     */
    private static String padSpaces(int count) {
        return count > 0 ? " ".repeat(count) : "";
    }
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String PURPLE = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";
    public static final String BOLD = "\u001B[1m";

    // 边框字符
    private static final String TOP_LEFT = "╔";
    private static final String TOP_RIGHT = "╗";
    private static final String BOTTOM_LEFT = "╚";
    private static final String BOTTOM_RIGHT = "╝";
    private static final String HORIZONTAL = "═";
    private static final String VERTICAL = "║";
    private static final String T_DOWN = "╦";
    private static final String T_UP = "╩";
    private static final String T_RIGHT = "╠";
    private static final String T_LEFT = "╣";
    private static final String CROSS = "╬";

    /**
     * 打印标题框
     */
    public static void printTitle(String title) {
        int displayWidth = getDisplayWidth(title);
        int width = Math.max(displayWidth + 4, 50);
        String border = HORIZONTAL.repeat(width - 2);
        
        System.out.println(TOP_LEFT + border + TOP_RIGHT);
        System.out.println(VERTICAL + centerText(title, width - 2) + VERTICAL);
        System.out.println(BOTTOM_LEFT + border + BOTTOM_RIGHT);
    }

    /**
     * 打印分隔线
     */
    public static void printSeparator(int width) {
        System.out.println("─".repeat(width));
    }

    /**
     * 打印带标题的分隔线
     */
    public static void printSeparator(String title) {
        int totalWidth = 60;
        int titleDisplayWidth = getDisplayWidth(title) + 2;
        int sideLen = (totalWidth - titleDisplayWidth) / 2;
        System.out.println("─".repeat(sideLen) + " " + title + " " + "─".repeat(sideLen));
    }

    /**
     * 居中文本
     */
    public static String centerText(String text, int width) {
        int displayWidth = getDisplayWidth(text);
        if (displayWidth >= width) return text;
        int padding = (width - displayWidth) / 2;
        return padSpaces(padding) + text + padSpaces(width - displayWidth - padding);
    }

    /**
     * 左对齐文本
     */
    public static String leftPad(String text, int width) {
        int displayWidth = getDisplayWidth(text);
        if (displayWidth >= width) return text;
        return text + padSpaces(width - displayWidth);
    }

    /**
     * 右对齐文本
     */
    public static String rightPad(String text, int width) {
        int displayWidth = getDisplayWidth(text);
        if (displayWidth >= width) return text;
        return padSpaces(width - displayWidth) + text;
    }

    /**
     * 打印进度条
     */
    public static void printProgressBar(String label, float percentage, int width) {
        int filled = (int) (percentage / 100 * width);
        int empty = width - filled;
        
        StringBuilder bar = new StringBuilder();
        bar.append(label).append(" [");
        bar.append("█".repeat(filled));
        bar.append("░".repeat(empty));
        bar.append("] ");
        bar.append(String.format("%.1f%%", percentage));
        
        System.out.println(bar);
    }

    /**
     * 打印带颜色的进度条
     */
    public static void printColorProgressBar(String label, float percentage, int width) {
        int filled = (int) (percentage / 100 * width);
        int empty = width - filled;
        
        String color;
        if (percentage >= 80) color = GREEN;
        else if (percentage >= 60) color = YELLOW;
        else color = RED;
        
        StringBuilder bar = new StringBuilder();
        bar.append(leftPad(label, 15)).append(" [");
        bar.append(color).append("█".repeat(filled)).append(RESET);
        bar.append("░".repeat(empty));
        bar.append("] ");
        bar.append(color).append(String.format("%5.1f%%", percentage)).append(RESET);
        
        System.out.println(bar);
    }

    /**
     * 打印简单表格
     */
    public static void printTable(String[] headers, String[][] data) {
        int cols = headers.length;
        int[] widths = new int[cols];
        
        // 计算每列宽度（使用显示宽度）
        for (int i = 0; i < cols; i++) {
            widths[i] = getDisplayWidth(headers[i]);
            for (String[] row : data) {
                if (i < row.length && row[i] != null) {
                    widths[i] = Math.max(widths[i], getDisplayWidth(row[i]));
                }
            }
            widths[i] += 2; // 左右各留1空格
        }
        
        // 打印表头
        printTableBorder(widths, TOP_LEFT, T_DOWN, TOP_RIGHT);
        printTableRow(headers, widths);
        printTableBorder(widths, T_RIGHT, CROSS, T_LEFT);
        
        // 打印数据行
        for (String[] row : data) {
            printTableRow(row, widths);
        }
        
        // 打印底边
        printTableBorder(widths, BOTTOM_LEFT, T_UP, BOTTOM_RIGHT);
    }

    private static void printTableBorder(int[] widths, String left, String middle, String right) {
        StringBuilder sb = new StringBuilder(left);
        for (int i = 0; i < widths.length; i++) {
            sb.append(HORIZONTAL.repeat(widths[i]));
            if (i < widths.length - 1) sb.append(middle);
        }
        sb.append(right);
        System.out.println(sb);
    }

    private static void printTableRow(String[] cells, int[] widths) {
        StringBuilder sb = new StringBuilder(VERTICAL);
        for (int i = 0; i < widths.length; i++) {
            String cell = (i < cells.length && cells[i] != null) ? cells[i] : "";
            sb.append(centerText(cell, widths[i]));
            sb.append(VERTICAL);
        }
        System.out.println(sb);
    }

    /**
     * 打印信息框
     */
    public static void printInfoBox(String title, String... lines) {
        int maxLen = getDisplayWidth(title);
        for (String line : lines) {
            maxLen = Math.max(maxLen, getDisplayWidth(line));
        }
        int width = maxLen + 4;
        
        System.out.println(TOP_LEFT + HORIZONTAL.repeat(width) + TOP_RIGHT);
        System.out.println(VERTICAL + " " + BOLD + leftPad(title, width - 1) + RESET + VERTICAL);
        System.out.println(T_RIGHT + "─".repeat(width) + T_LEFT);
        
        for (String line : lines) {
            System.out.println(VERTICAL + " " + leftPad(line, width - 1) + VERTICAL);
        }
        
        System.out.println(BOTTOM_LEFT + HORIZONTAL.repeat(width) + BOTTOM_RIGHT);
    }

    /**
     * 打印成功消息
     */
    public static void printSuccess(String message) {
        System.out.println(GREEN + "[OK] " + message + RESET);
    }

    /**
     * 打印错误消息
     */
    public static void printError(String message) {
        System.out.println(RED + "[ERROR] " + message + RESET);
    }

    /**
     * 打印警告消息
     */
    public static void printWarning(String message) {
        System.out.println(YELLOW + "[WARN] " + message + RESET);
    }

    /**
     * 打印信息消息
     */
    public static void printInfo(String message) {
        System.out.println(CYAN + "[INFO] " + message + RESET);
    }

    /**
     * 打印带图标的列表项
     */
    public static void printListItem(String icon, String text) {
        System.out.println("  " + icon + " " + text);
    }

    /**
     * 清屏（Windows）
     */
    public static void clearScreen() {
        try {
            new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
        } catch (Exception e) {
            // 如果清屏失败，打印空行
            for (int i = 0; i < 50; i++) System.out.println();
        }
    }

    /**
     * 打印加载动画（简化版）
     */
    public static void printLoading(String message, int dots) {
        System.out.print("\r" + message + ".".repeat(dots % 4) + "   ");
    }

    /**
     * 打印横向柱状图
     */
    public static void printBarChart(String[] labels, float[] values, float maxValue) {
        int maxBarWidth = 40;
        int maxLabelLen = 0;
        for (String label : labels) {
            maxLabelLen = Math.max(maxLabelLen, getDisplayWidth(label));
        }
        
        for (int i = 0; i < labels.length; i++) {
            String label = leftPad(labels[i], maxLabelLen);
            int barLen = (int) (values[i] / maxValue * maxBarWidth);
            String bar = "█".repeat(barLen);
            System.out.printf("%s │%s %.1f%n", label, bar, values[i]);
        }
    }
}
