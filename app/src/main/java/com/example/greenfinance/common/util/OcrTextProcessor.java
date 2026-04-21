package com.example.greenfinance.common.util;

import android.graphics.Rect;
import android.util.Log;

import com.google.mlkit.vision.text.Text;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * OCR文本处理器
 * 用于处理ML Kit返回的文本数据，实现：
 * 1. 重建文本内容的正确阅读顺序
 * 2. 识别并提取文档中的表格结构
 */
public class OcrTextProcessor {

    private static final String TAG = "OcrTextProcessor";
    private static final float LINE_SPACING_THRESHOLD = 1.5f; // 行间距阈值
    private static final float TABLE_CELL_THRESHOLD = 0.8f; // 表格单元格判定阈值

    /**
     * 处理OCR结果，返回结构化的文本数据
     * @param text ML Kit识别的文本
     * @return 处理后的结构化文本数据
     */
    public static OcrProcessedResult processOcrResult(Text text) {
        if (text == null || text.getTextBlocks().isEmpty()) {
            return new OcrProcessedResult();
        }

        // 1. 重建阅读顺序
        List<TextBlockWithPosition> sortedBlocks = rebuildReadingOrder(text);
        
        // 2. 识别表格结构
        List<TableStructure> tables = identifyTables(sortedBlocks);
        
        // 3. 提取有序文本
        List<String> orderedTextLines = extractOrderedText(sortedBlocks, tables);
        
        // 4. 优化文本处理，移除无效行和重复内容
        orderedTextLines = optimizeTextLines(orderedTextLines);
        
        return new OcrProcessedResult(orderedTextLines, tables);
    }
    
    /**
     * 优化文本行，移除无效内容和重复行
     */
    private static List<String> optimizeTextLines(List<String> lines) {
        List<String> optimizedLines = new ArrayList<>();
        List<String> seenLines = new ArrayList<>();
        
        for (String line : lines) {
            // 移除空行和纯空白行
            if (line == null || line.trim().isEmpty()) {
                continue;
            }
            
            // 移除重复行
            if (seenLines.contains(line)) {
                continue;
            }
            
            // 移除过短的行（可能是噪声）
            if (line.length() < 2) {
                continue;
            }
            
            // 移除包含特殊字符过多的行
            if (hasTooManySpecialChars(line)) {
                continue;
            }
            
            optimizedLines.add(line);
            seenLines.add(line);
        }
        
        return optimizedLines;
    }
    
    /**
     * 检查字符串是否包含过多特殊字符
     */
    private static boolean hasTooManySpecialChars(String text) {
        int specialCharCount = 0;
        for (char c : text.toCharArray()) {
            if (!Character.isLetterOrDigit(c) && !Character.isWhitespace(c)) {
                specialCharCount++;
            }
        }
        return specialCharCount > text.length() * 0.5;
    }

    /**
     * 重建文本阅读顺序
     * 考虑文本块的空间位置、字体大小、行间距等因素
     */
    private static List<TextBlockWithPosition> rebuildReadingOrder(Text text) {
        List<TextBlockWithPosition> blocks = new ArrayList<>();
        
        // 转换为带位置信息的文本块
        for (Text.TextBlock block : text.getTextBlocks()) {
            if (block.getText() != null && !block.getText().trim().isEmpty()) {
                blocks.add(new TextBlockWithPosition(block));
            }
        }
        
        // 按阅读顺序排序
        Collections.sort(blocks, new ReadingOrderComparator());
        
        return blocks;
    }

    /**
     * 识别表格结构
     */
    private static List<TableStructure> identifyTables(List<TextBlockWithPosition> blocks) {
        List<TableStructure> tables = new ArrayList<>();
        
        // 1. 聚类文本块，寻找可能的表格区域
        List<List<TextBlockWithPosition>> potentialTables = clusterTableBlocks(blocks);
        
        // 2. 对每个潜在表格进行结构分析
        for (List<TextBlockWithPosition> tableBlocks : potentialTables) {
            TableStructure table = analyzeTableStructure(tableBlocks);
            if (table != null && table.getRows().size() > 1) {
                tables.add(table);
            }
        }
        
        return tables;
    }

    /**
     * 提取有序文本
     */
    private static List<String> extractOrderedText(List<TextBlockWithPosition> sortedBlocks, List<TableStructure> tables) {
        List<String> orderedLines = new ArrayList<>();
        
        for (TextBlockWithPosition block : sortedBlocks) {
            // 检查是否是表格单元格
            boolean isTableCell = false;
            for (TableStructure table : tables) {
                if (table.containsBlock(block)) {
                    isTableCell = true;
                    break;
                }
            }
            
            if (!isTableCell) {
                // 普通文本块，按行提取
                for (Text.Line line : block.getBlock().getLines()) {
                    String lineText = line.getText();
                    if (lineText != null && !lineText.trim().isEmpty()) {
                        orderedLines.add(lineText.trim());
                    }
                }
            }
        }
        
        // 添加表格内容
        for (TableStructure table : tables) {
            orderedLines.add("[表格开始]");
            for (List<String> row : table.getRows()) {
                StringBuilder rowText = new StringBuilder();
                for (int i = 0; i < row.size(); i++) {
                    rowText.append(row.get(i));
                    if (i < row.size() - 1) {
                        rowText.append("\t");
                    }
                }
                orderedLines.add(rowText.toString());
            }
            orderedLines.add("[表格结束]");
        }
        
        return orderedLines;
    }

    /**
     * 聚类表格块
     */
    private static List<List<TextBlockWithPosition>> clusterTableBlocks(List<TextBlockWithPosition> blocks) {
        List<List<TextBlockWithPosition>> clusters = new ArrayList<>();
        boolean[] visited = new boolean[blocks.size()];
        
        for (int i = 0; i < blocks.size(); i++) {
            if (!visited[i]) {
                List<TextBlockWithPosition> cluster = new ArrayList<>();
                PriorityQueue<Integer> queue = new PriorityQueue<>();
                queue.offer(i);
                visited[i] = true;
                
                while (!queue.isEmpty()) {
                    int current = queue.poll();
                    TextBlockWithPosition currentBlock = blocks.get(current);
                    cluster.add(currentBlock);
                    
                    for (int j = 0; j < blocks.size(); j++) {
                        if (!visited[j]) {
                            TextBlockWithPosition otherBlock = blocks.get(j);
                            if (isPotentialTableCell(currentBlock, otherBlock)) {
                                queue.offer(j);
                                visited[j] = true;
                            }
                        }
                    }
                }
                
                if (cluster.size() >= 4) { // 至少4个块才可能是表格
                    clusters.add(cluster);
                }
            }
        }
        
        return clusters;
    }

    /**
     * 分析表格结构
     */
    private static TableStructure analyzeTableStructure(List<TextBlockWithPosition> blocks) {
        if (blocks.isEmpty()) {
            return null;
        }
        
        // 1. 按行分组
        List<List<TextBlockWithPosition>> rows = groupBlocksByRows(blocks);
        if (rows.size() < 2) {
            return null;
        }
        
        // 2. 按列排序每行的块
        List<List<String>> tableRows = new ArrayList<>();
        for (List<TextBlockWithPosition> rowBlocks : rows) {
            // 按水平位置排序
            Collections.sort(rowBlocks, (a, b) -> {
                return Integer.compare(a.getBounds().left, b.getBounds().left);
            });
            
            List<String> rowText = new ArrayList<>();
            for (TextBlockWithPosition block : rowBlocks) {
                rowText.add(block.getBlock().getText().trim());
            }
            tableRows.add(rowText);
        }
        
        return new TableStructure(tableRows);
    }

    /**
     * 按行分组文本块
     */
    private static List<List<TextBlockWithPosition>> groupBlocksByRows(List<TextBlockWithPosition> blocks) {
        List<List<TextBlockWithPosition>> rows = new ArrayList<>();
        
        // 按垂直位置排序
        Collections.sort(blocks, (a, b) -> {
            return Integer.compare(a.getBounds().top, b.getBounds().top);
        });
        
        if (blocks.isEmpty()) {
            return rows;
        }
        
        List<TextBlockWithPosition> currentRow = new ArrayList<>();
        currentRow.add(blocks.get(0));
        
        for (int i = 1; i < blocks.size(); i++) {
            TextBlockWithPosition current = blocks.get(i);
            TextBlockWithPosition previous = blocks.get(i - 1);
            
            // 计算垂直距离
            int verticalDistance = current.getBounds().top - previous.getBounds().bottom;
            float avgHeight = (previous.getBounds().height() + current.getBounds().height()) / 2f;
            
            if (verticalDistance <= avgHeight * LINE_SPACING_THRESHOLD) {
                // 同一行
                currentRow.add(current);
            } else {
                // 新行
                rows.add(currentRow);
                currentRow = new ArrayList<>();
                currentRow.add(current);
            }
        }
        
        if (!currentRow.isEmpty()) {
            rows.add(currentRow);
        }
        
        return rows;
    }

    /**
     * 判断两个块是否可能是表格单元格
     */
    private static boolean isPotentialTableCell(TextBlockWithPosition block1, TextBlockWithPosition block2) {
        Rect rect1 = block1.getBounds();
        Rect rect2 = block2.getBounds();
        
        // 计算水平和垂直重叠度
        int horizontalOverlap = Math.max(0, Math.min(rect1.right, rect2.right) - Math.max(rect1.left, rect2.left));
        int verticalOverlap = Math.max(0, Math.min(rect1.bottom, rect2.bottom) - Math.max(rect1.top, rect2.top));
        
        // 计算水平和垂直距离
        int horizontalDistance = Math.min(
                Math.abs(rect1.right - rect2.left),
                Math.abs(rect2.right - rect1.left)
        );
        int verticalDistance = Math.min(
                Math.abs(rect1.bottom - rect2.top),
                Math.abs(rect2.bottom - rect1.top)
        );
        
        // 检查是否在同一行或同一列
        boolean sameRow = Math.abs(rect1.centerY() - rect2.centerY()) < (rect1.height() + rect2.height()) / 2f * LINE_SPACING_THRESHOLD;
        boolean sameColumn = Math.abs(rect1.centerX() - rect2.centerX()) < (rect1.width() + rect2.width()) / 2f * TABLE_CELL_THRESHOLD;
        
        // 检查距离是否足够近
        boolean closeHorizontally = horizontalDistance < rect1.width() * 2;
        boolean closeVertically = verticalDistance < rect1.height() * 2;
        
        return (sameRow || sameColumn) && (closeHorizontally || closeVertically);
    }

    /**
     * 阅读顺序比较器
     */
    private static class ReadingOrderComparator implements Comparator<TextBlockWithPosition> {
        @Override
        public int compare(TextBlockWithPosition o1, TextBlockWithPosition o2) {
            // 先按垂直位置排序（从上到下）
            int verticalDiff = o1.getBounds().top - o2.getBounds().top;
            if (Math.abs(verticalDiff) > o1.getBounds().height() * LINE_SPACING_THRESHOLD) {
                return verticalDiff;
            }
            // 垂直位置相近时，按水平位置排序（从左到右）
            return o1.getBounds().left - o2.getBounds().left;
        }
    }

    /**
     * 带位置信息的文本块
     */
    private static class TextBlockWithPosition {
        private final Text.TextBlock block;
        private final Rect bounds;
        
        public TextBlockWithPosition(Text.TextBlock block) {
            this.block = block;
            Rect tempBounds = block.getBoundingBox();
            this.bounds = tempBounds != null ? tempBounds : new Rect();
        }
        
        public Text.TextBlock getBlock() {
            return block;
        }
        
        public Rect getBounds() {
            return bounds;
        }
    }

    /**
     * 表格结构
     */
    public static class TableStructure {
        private final List<List<String>> rows;
        
        public TableStructure(List<List<String>> rows) {
            this.rows = rows;
        }
        
        public List<List<String>> getRows() {
            return rows;
        }
        
        public boolean containsBlock(TextBlockWithPosition block) {
            // 简化实现，实际应检查块是否在表格区域内
            return false;
        }
    }

    /**
     * OCR处理结果
     */
    public static class OcrProcessedResult {
        private final List<String> orderedTextLines;
        private final List<TableStructure> tables;
        
        public OcrProcessedResult() {
            this.orderedTextLines = new ArrayList<>();
            this.tables = new ArrayList<>();
        }
        
        public OcrProcessedResult(List<String> orderedTextLines, List<TableStructure> tables) {
            this.orderedTextLines = orderedTextLines;
            this.tables = tables;
        }
        
        public List<String> getOrderedTextLines() {
            return orderedTextLines;
        }
        
        public List<TableStructure> getTables() {
            return tables;
        }
    }
}
