package angst.angstapi.gui;



import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * 分页菜单
 * 支持分页浏览大量内容的菜单
 */
public class PageMenu extends Menu {
    private final int pageSize;
    private int currentPage;
    private final List<MenuItem> items = new ArrayList<>();
    private final Supplier<List<MenuItem>> contentSupplier;
    
    /**
     * 构造方法
     * @param id 菜单ID
     * @param title 菜单标题
     * @param size 菜单大小
     * @param pageSize 每页大小
     * @param contentSupplier 内容供应器
     */
    public PageMenu(String id, String title, int size, int pageSize, Supplier<List<MenuItem>> contentSupplier) {
        super(id, title, size);
        this.pageSize = pageSize;
        this.currentPage = 0;
        this.contentSupplier = contentSupplier;
        loadContent();
        updatePage();
    }
    
    /**
     * 加载内容
     */
    private void loadContent() {
        if (contentSupplier != null) {
            items.clear();
            items.addAll(contentSupplier.get());
        }
    }
    
    /**
     * 更新当前页面
     */
    public void updatePage() {
        // 清空菜单
        for (int i = 0; i < getSize(); i++) {
            removeItem(i);
        }
        
        // 计算起始和结束索引
        int start = currentPage * pageSize;
        int end = Math.min(start + pageSize, items.size());
        
        // 添加页面内容
        int slot = 0;
        for (int i = start; i < end && slot < getSize() - 9; i++) {
            setItem(slot++, items.get(i));
        }
        
        // 添加分页控制按钮
        addPaginationControls();
    }
    
    /**
     * 添加分页控制按钮
     */
    private void addPaginationControls() {
        // 上一页按钮
        if (currentPage > 0) {
            // 这里可以添加上一页按钮
        }
        
        // 页码显示
        int totalPages = (items.size() + pageSize - 1) / pageSize;
        // 这里可以添加页码显示
        
        // 下一页按钮
        if (currentPage < totalPages - 1) {
            // 这里可以添加下一页按钮
        }
    }
    
    /**
     * 转到上一页
     * @return 是否成功
     */
    public boolean previousPage() {
        if (currentPage > 0) {
            currentPage--;
            updatePage();
            return true;
        }
        return false;
    }
    
    /**
     * 转到下一页
     * @return 是否成功
     */
    public boolean nextPage() {
        int totalPages = (items.size() + pageSize - 1) / pageSize;
        if (currentPage < totalPages - 1) {
            currentPage++;
            updatePage();
            return true;
        }
        return false;
    }
    
    /**
     * 获取当前页码
     * @return 当前页码
     */
    public int getCurrentPage() {
        return currentPage;
    }
    
    /**
     * 获取总页数
     * @return 总页数
     */
    public int getTotalPages() {
        return (items.size() + pageSize - 1) / pageSize;
    }
    
    /**
     * 刷新内容
     */
    public void refresh() {
        loadContent();
        currentPage = 0;
        updatePage();
    }
}