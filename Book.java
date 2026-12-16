package 实验四_图书馆智能检索系统;

/**
 * 实验四：图书馆智能检索系统
 *
 * Book —— 图书类
 *
 * 功能：封装图书信息（ISBN、书名、分类、借阅状态、借阅次数）。
 */
public class Book {

    private String isbn;          // ISBN 编号
    private String name;          // 书名
    private String category;      // 分类
    private boolean borrowed;     // 是否已借出
    private int borrowCount;      // 借阅次数

    public Book(String isbn, String name, String category) {
        this.isbn = isbn;
        this.name = name;
        this.category = category;
        this.borrowed = false;
        this.borrowCount = 0;
    }

    public String getIsbn() { return isbn; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public boolean isBorrowed() { return borrowed; }
    public void setBorrowed(boolean borrowed) { this.borrowed = borrowed; }
    public int getBorrowCount() { return borrowCount; }
    public void addBorrowCount() { this.borrowCount++; }

    @Override
    public String toString() {
        return "ISBN:" + isbn + " 书名:" + name + " 分类:" + category
                + " 状态:" + (borrowed ? "已借出" : "在馆") + " 借阅次数:" + borrowCount;
    }
}
