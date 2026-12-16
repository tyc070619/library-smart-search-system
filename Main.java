package 实验四_图书馆智能检索系统;

import java.util.Scanner;

/**
 * 实验四：图书馆智能检索系统
 *
 * Main —— 主程序入口
 *
 * 功能：提供交互式控制台菜单，用户输入数字编号执行对应功能，
 *       循环运行直到选择退出系统。
 */
public class Main {

    public static void main(String[] args) {
        LibrarySystem system = new LibrarySystem();
        Scanner sc = new Scanner(System.in);

        System.out.println("========================================");
        System.out.println("      欢迎使用图书馆智能检索系统");
        System.out.println("========================================");
        System.out.println("============= 功能菜单 =============");
        System.out.println("  1. 图书录入");
        System.out.println("  2. ISBN 查询");
        System.out.println("  3. 分类展示");
        System.out.println("  4. 借阅图书");
        System.out.println("  5. 归还图书");
        System.out.println("  6. 热门排行");
        System.out.println("  7. 模糊搜索");
        System.out.println("  8. 图书推荐");
        System.out.println("  9. 图书列表");
        System.out.println("  0. 退出系统");
        System.out.println("====================================");

        while (true) {
            System.out.println();
            System.out.print("请输入功能编号：");

            String input = sc.nextLine().trim();
            int choice;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("输入无效，请输入数字编号！");
                continue;
            }

            switch (choice) {
                case 1: {
                    System.out.print("请输入 ISBN：");
                    String isbn = sc.nextLine().trim();
                    System.out.print("请输入书名：");
                    String name = sc.nextLine().trim();
                    System.out.print("请输入分类：");
                    String category = sc.nextLine().trim();
                    system.addBook(new Book(isbn, name, category));
                    break;
                }
                case 2: {
                    System.out.print("请输入要查询的 ISBN：");
                    system.search(sc.nextLine().trim());
                    break;
                }
                case 3:
                    system.showCategory();
                    break;
                case 4: {
                    System.out.print("请输入要借阅图书的 ISBN：");
                    system.borrow(sc.nextLine().trim());
                    break;
                }
                case 5: {
                    System.out.print("请输入要归还图书的 ISBN：");
                    system.back(sc.nextLine().trim());
                    break;
                }
                case 6:
                    system.hotRank();
                    break;
                case 7: {
                    System.out.print("请输入搜索关键字：");
                    system.fuzzySearch(sc.nextLine().trim());
                    break;
                }
                case 8:
                    system.recommend();
                    break;
                case 9:
                    system.showAll();
                    break;
                case 0:
                    System.out.println("感谢使用图书馆智能检索系统，再见！");
                    sc.close();
                    return;
                default:
                    System.out.println("没有该功能，请重新输入！");
            }
        }
    }
}
