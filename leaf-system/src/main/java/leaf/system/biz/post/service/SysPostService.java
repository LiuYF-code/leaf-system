package leaf.system.biz.post.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import leaf.system.annotate.DistributedLock;
import leaf.system.enums.DistributedLockEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import leaf.system.enums.CommonEnum;
import leaf.system.constant.message.ResponseMessage;
import leaf.system.model.ApiResponse;
import leaf.system.biz.post.domain.dto.SysPostDTO;
import leaf.system.biz.post.domain.vo.SysPostVO;
import leaf.system.biz.post.domain.po.SysPostPO;
import leaf.system.biz.post.mapper.SysPostMapper;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统-岗位模块 服务类
 *
 * @author LiuYF
 * @since 2026-12-21
 */
@Service
public class SysPostService {
    @Autowired
    private SysPostMapper mapper;

    /**
     * 获取单个
     *
     * @param id 数据标识符
     * @return ApiResponse
     */
    public ApiResponse get(String id) {
        SysPostPO po = mapper.selectOne(
                new LambdaQueryWrapper<SysPostPO>()
                        .select(
                                SysPostPO::getId,
                                SysPostPO::getPostName,
                                SysPostPO::getIsDisable,
                                SysPostPO::getSort,
                                SysPostPO::getMemo
                        )
                        .eq(SysPostPO::getId, id)
                        .last("limit 1")
        );
        return ApiResponse.success(new SysPostVO(po));
    }

    /**
     * 获取分页
     *
     * @param dto SysPostDTO
     * @return ApiResponse
     */
    public ApiResponse getPage(SysPostDTO dto) {
        // 主表条件构造器
        LambdaQueryWrapper<SysPostPO> queryWrapper = new LambdaQueryWrapper<SysPostPO>()
                .select(
                        SysPostPO::getId,
                        SysPostPO::getPostName,
                        SysPostPO::getIsDisable,
                        SysPostPO::getSort,
                        SysPostPO::getMemo
                )
                .like(StringUtils.isNotEmpty(dto.getPostName()), SysPostPO::getPostName, dto.getPostName())
                .like(StringUtils.isNotEmpty(dto.getIsDisable()), SysPostPO::getIsDisable, dto.getIsDisable())
                .orderByDesc(SysPostPO::getSort);

        // 查询主表
        Page<SysPostPO> mainPage = mapper.selectPage(new Page<>(dto.getPageNum(), dto.getPageSize()), queryWrapper);
        List<SysPostVO> mainList = mainPage.getRecords().stream()
                .map(SysPostVO::new)
                .collect(Collectors.toList());

        return ApiResponse.success(mainList).count(mainPage.getTotal());
    }

    /**
     * 获取分页
     *
     * @return ApiResponse
     */
    public ApiResponse getList() {
        // 查询主表
        List<SysPostPO> mainList = mapper.selectList(
                new LambdaQueryWrapper<SysPostPO>()
                        .select(SysPostPO::getId, SysPostPO::getPostName)
        );
        return ApiResponse.success(mainList);
    }

    /**
     * 添加
     *
     * @param dto SysPostDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse add(SysPostDTO dto) {
        SysPostPO po = new SysPostPO();
        po.setPostName(dto.getPostName());
        po.setIsDisable(dto.getIsDisable());
        po.setMemo(dto.getMemo());
        int n = mapper.insert(po);

        if (n > 0) {
            // 修改排序
            mapper.update(
                    new LambdaUpdateWrapper<SysPostPO>()
                            .set(SysPostPO::getSort, po.getId())
                            .eq(SysPostPO::getId, po.getId())
            );
            return ApiResponse.success(new SysPostVO(po));
        }
        return ApiResponse.error("操作失败");
    }

    /**
     * 修改
     *
     * @param dto SysPostDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse update(SysPostDTO dto) {
        // 校验请求参数
        if (dto.getId() == null) {
            return ApiResponse.error(ResponseMessage.ID_EMPTY);
        }

        int n = mapper.update(
                // 必须传 PO 才能触发修改时间的自动填充
                new SysPostPO(),
                new LambdaUpdateWrapper<SysPostPO>()
                        .set(SysPostPO::getPostName, dto.getPostName())
                        .set(SysPostPO::getIsDisable, dto.getIsDisable())
                        .set(SysPostPO::getMemo, dto.getMemo())
                        .eq(SysPostPO::getId, dto.getId())
        );
        return n > 0 ? ApiResponse.success() : ApiResponse.error("操作失败");
    }

    /**
     * 删除
     *
     * @param id id 数据标识符
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse delete(String id) {
        int n = mapper.delete(
                new LambdaQueryWrapper<SysPostPO>()
                        .eq(SysPostPO::getId, id)
        );
        return n > 0 ? ApiResponse.success() : ApiResponse.error("操作失败");
    }

    /**
     * 排序
     *
     * @param dto SysPostDTO
     * @return ApiResponse
     */
    @DistributedLock(
            name = "ls-post-sort",
            waitTime = 30,
            failStrategy = DistributedLockEnum.FailStrategy.RETURN
    )
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse sort(SysPostDTO dto) {
        if(dto.getId() == null) {
            return ApiResponse.error(ResponseMessage.ID_EMPTY);
        }

        if(dto.getNewSort() == null) {
            return ApiResponse.error("新排序不能为空");
        }

        // 1. 获取当前岗位
        SysPostPO currentPostPO = mapper.selectOne(
                new LambdaQueryWrapper<SysPostPO>()
                        .select(SysPostPO::getId, SysPostPO::getSort)
                        .eq(SysPostPO::getId, dto.getId())
        );

        if(currentPostPO == null) {
            return ApiResponse.error("当前岗位不存在");
        }

        int sort = currentPostPO.getSort();
        int newSort = dto.getNewSort();

        if (sort < newSort)
        // 2. 向上移
        {
            // 查询最大排序
            int maxSort = mapper.getMaxSort();

            if (sort >= maxSort) {
                return ApiResponse.error("排序失败，这已经是第一条数据");
            }

            // 2.1 将 > 当前排序 和 <= 新排序 的数据排序 -1
            mapper.updateSortReduce(sort, newSort);
        } else if (sort > newSort)
        // 3. 向下移
        {
            if (sort <= 1) {
                return ApiResponse.error("排序失败，这已经是最后一条数据");
            }

            // 3.1 将 < 当前排序 和 >= 新排序 的数据排序 +1
            mapper.updateSortAdd(sort, newSort);
        }

        // 4. 将当前岗位的排序更新为 新排序
        mapper.update(
                new SysPostPO(),
                new LambdaUpdateWrapper<SysPostPO>()
                        .set(SysPostPO::getSort, dto.getNewSort())
                        .eq(SysPostPO::getId, dto.getId())
        );
        return ApiResponse.success();
    }
}
