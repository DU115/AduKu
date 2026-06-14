package com.unionbiz.admin.modules.content.service;

import com.unionbiz.admin.modules.content.dto.ArticleDTO;
import com.unionbiz.admin.modules.content.vo.ArticleVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;

import java.util.List;

/**
 * 文章管理服务接口
 *
 * @author UnionBiz Team
 */
public interface ArticleService {

    /**
     * 分页查询文章列表
     *
     * @param pageParam  分页参数
     * @param categoryId 分类ID（可选）
     * @param title      标题（可选）
     * @param isShow     显示状态（可选）
     * @return 文章列表
     */
    R<List<ArticleVO>> listArticles(PageParam pageParam, Long categoryId, String title, Integer isShow);

    /**
     * 根据ID查询文章详情
     *
     * @param id 文章ID
     * @return 文章详情
     */
    ArticleVO getArticleById(Long id);

    /**
     * 创建文章
     *
     * @param dto 文章信息
     * @return 文章ID
     */
    Long createArticle(ArticleDTO dto);

    /**
     * 更新文章
     *
     * @param id  文章ID
     * @param dto 文章信息
     */
    void updateArticle(Long id, ArticleDTO dto);

    /**
     * 删除文章
     *
     * @param id 文章ID
     */
    void deleteArticle(Long id);

    /**
     * 增加文章浏览量
     *
     * @param id 文章ID
     */
    void incrementReadCount(Long id);
}
