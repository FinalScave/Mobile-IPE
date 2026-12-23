package com.rapid.api.framework.common.credential;

import com.rapid.internal.assembly.common.CredentialManagerAssembler;
import com.rapid.framework.extension.annotation.AssembleBy;
import com.rapid.framework.service.Service;

/**
 * 凭证管理器接口
 */
@AssembleBy(CredentialManagerAssembler.class)
public interface CredentialManager extends Service {
    /**
     * 创建一个凭证属性
     * @param requester 当前操作的请求对象
     * @param key 键名
     */
    CredentialAttrs createAttrs(Object requester, String key);

    /**
     * 设置凭证
     * @param attrs 凭证属性
     * @param credential 凭证信息
     */
    void set(CredentialAttrs attrs, Credential credential);

    /**
     * 仅设置密码
     */
    void setPassword(CredentialAttrs attrs, String password);

    /**
     * 获取凭证
     */
    Credential get(CredentialAttrs attrs);

    /**
     * 仅获取密码
     */
    String getPassword(CredentialAttrs attrs);
}
