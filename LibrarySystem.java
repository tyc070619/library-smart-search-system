package 实验四_图书馆智能检索系统;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.TreeMap;

/**
 * 实验四：图书馆智能检索系统
 *
 * LibrarySystem —— 图书管理系统核心类
 *
 * 功能：基于 HashMap 实现 ISBN 快速查询，基于 TreeMap 实现分类管理，
 *       基于 PriorityQueue 实现热门图书统计，支持借阅、归还、模糊搜索、推荐。
 *
 * 核心数据结构：HashMap（O(1) 检索）、TreeMap（红黑树有序）、PriorityQueue（堆）。
 */
public class LibrarySystem {

    /** ISBN -> 图书对象，用于快速查询（O(1)） */
    private Map<String, Book> books = new HashMap<>();

    /** 分类 -> 该分类下的图书列表，TreeMap 按分类名自动排序 */
    private Map<String, List<Book>> categories = new TreeMap<>();

    /**
     * 图书录入
     */
    public void addBook(Book book) {
        books.put(book.getIsbn(), book);
        categories.putIfAbsent(book.getCategory(), new ArrayList<>());
        categories.get(book.getCategory()).add(book);
        System.out.println("图书录入成功：" + book.getName());
    }

    /**
     * ISBN 快速查询
     */
    public void search(String isbn) {
        Book book = books.get(isbn);
        if (book == null) {
            System.out.println("图书不存在");
        } else {
            System.out.println(book);
        }
    }

    /**
     * 分类展示（TreeMap 自动按分类名排序）
     */
    public void showCategory() {
        if (categories.isEmpty()) {
            System.out.println("暂无图书");
            return;
        }
        System.out.println("========== 图书分类 ==========");
        for (String key : categories.keySet()) {
            System.out.println("分类：" + key);
            for (Book book : categories.get(key)) {
                System.out.println("  " + book);
            }
        }
        System.out.println("=============================");
    }

    /**
     * 图书借阅
     */
    public void borrow(String isbn) {
        Book book = books.get(isbn);
        if (book == null) {
            System.out.println("图书不存在");
            return;
        }
        if (book.isBorrowed()) {
            System.out.println("该书已借出");
            return;
        }
        book.setBorrowed(true);
        book.addBorrowCount();
        System.out.println("借阅成功：" + book.getName());
    }

    /**
     * 图书归还
     */
    public void back(String isbn) {
        Book book = books.get(isbn);
        if (book != null) {
            book.setBorrowed(false);
            System.out.println("归还成功：" + book.getName());
        } else {
            System.out.println("图书不存在");
        }
    }

    /**
     * 热门图书统计（Top10，按借阅次数降序）
     */
    public void hotRank() {
        if (books.isEmpty()) {
            System.out.println("暂无图书");
            return;
        }
        PriorityQueue<Book> hotBooks = new PriorityQueue<>((a, b) -> b.getBorrowCount() - a.getBorrowCount());
        hotBooks.addAll(books.values());
        System.out.println("========== 热门图书排行榜 ==========");
        int rank = 1;
        while (!hotBooks.isEmpty() && rank <= 10) {
            Book b = hotBooks.poll();
            System.out.println(rank++ + " " + b.getName() + " 借阅次数:" + b.getBorrowCount());
        }
        System.out.println("===================================");
    }

    /**
     * 模糊搜索（按书名关键字）
     */
    public void fuzzySearch(String keyword) {
        boolean found = false;
        System.out.println("搜索关键字：" + keyword);
        for (Book book : books.values()) {
            if (book.getName().contains(keyword)) {
                System.out.println(book);
                found = true;
            }
        }
        if (!found) {
            System.out.println("未找到相关图书");
        }
    }

    /**
     * 图书推荐（提高任务）：推荐借阅次数高且当前在馆的图书
     */
    public void recommend() {
        PriorityQueue<Book> hot = new PriorityQueue<>((a, b) -> b.getBorrowCount() - a.getBorrowCount());
        for (Book b : books.values()) {
            if (!b.isBorrowed()) {
                hot.add(b);
            }
        }
        if (hot.isEmpty()) {
            System.out.println("暂无可推荐的在馆图书");
            return;
        }
        System.out.println("========== 图书推荐（在馆且热门）==========");
        int rank = 1;
        while (!hot.isEmpty() && rank <= 5) {
            Book b = hot.poll();
            System.out.println(rank++ + " " + b.getName() + "（借阅 " + b.getBorrowCount() + " 次）");
        }
        System.out.println("==========================================");
    }

    /**
     * 输出全部图书列表
     */
    public void showAll() {
        if (books.isEmpty()) {
            System.out.println("暂无图书");
            return;
        }
        System.out.println("========== 图书列表 ==========");
        for (Book b : books.values()) {
            System.out.println(b);
        }
        System.out.println("=============================");
    }
}
