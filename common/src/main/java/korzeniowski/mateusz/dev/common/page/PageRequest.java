package korzeniowski.mateusz.dev.common.page;

public record PageRequest(
        Integer page,
        Integer size
) {
    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 100;

    public PageRequest {
        if (page == null || page < 0) page = DEFAULT_PAGE;
        if (size == null || size < 1) size = DEFAULT_SIZE;
        if (size > MAX_SIZE) size = MAX_SIZE;
    }

}
