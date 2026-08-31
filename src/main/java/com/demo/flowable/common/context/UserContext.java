package com.demo.flowable.common.context;

/**
 * 当前登录用户上下文（基于 {@link ScopedValue}）。
 *
 * <p>用户身份由 {@code AuthFilter} 在请求入口绑定到动态作用域，整个请求链（含虚拟线程
 * 派生的子线程）内可见；绑定在请求结束后自动失效，无需手动清理。
 * 注意：异步任务若提交到平台线程池（非虚拟线程），ScopedValue 不会自动传播，
 * 需在提交前显式捕获用户并传递。</p>
 */
public final class UserContext {

    private static final ScopedValue<LoginUser> CURRENT = ScopedValue.newInstance();

    private UserContext() {
    }

    /**
     * 当前登录用户；未绑定（如未认证）时返回 null。
     *
     * <p>注意：{@link ScopedValue#orElse} 不允许 null 默认值，须用 isBound 判断。</p>
     */
    public static LoginUser get() {
        return CURRENT.isBound() ? CURRENT.get() : null;
    }

    /**
     * 当前用户 ID（username），未登录返回 null。
     */
    public static String getUserId() {
        LoginUser user = get();
        return user == null ? null : user.userId();
    }

    /**
     * 当前用户姓名，未登录返回 null。
     */
    public static String getUsername() {
        LoginUser user = get();
        return user == null ? null : user.username();
    }

    /**
     * 在指定用户上下文中执行动作（受检异常可传播）。
     */
    public static <R, X extends Throwable> R callWith(LoginUser user,
                                                      ScopedValue.CallableOp<? extends R, X> action) throws X {
        return ScopedValue.where(CURRENT, user).call(action);
    }

    /**
     * 在指定用户上下文中执行动作。
     */
    public static void runWith(LoginUser user, Runnable action) {
        ScopedValue.where(CURRENT, user).run(action);
    }

    /** 登录用户信息 */
    public record LoginUser(String userId, String username) {
    }
}
