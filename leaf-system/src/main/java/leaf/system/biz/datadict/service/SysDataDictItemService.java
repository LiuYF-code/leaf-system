package leaf.system.biz.datadict.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import leaf.system.biz.datadict.domain.dto.SysDataDictItemDTO;
import leaf.system.biz.datadict.domain.po.SysDataDictItemPO;
import leaf.system.biz.datadict.domain.po.SysDataDictPO;
import leaf.system.biz.datadict.domain.vo.SysDataDictItemVO;
import leaf.system.biz.datadict.mapper.SysDataDictItemMapper;
import leaf.system.biz.datadict.mapper.SysDataDictMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import leaf.system.constant.message.ResponseMessage;
import leaf.system.core.SysUserManager;
import leaf.system.model.ApiResponse;

import java.util.*;

/**
 * 系统-数据字典项模块 服务类
 *
 * @author LiuYF
 * @since 2026-11-29
 */
@Service
public class SysDataDictItemService {
    @Autowired
    private SysDataDictItemMapper mapper;
    @Autowired
    private SysDataDictService dictService;
    @Autowired
    private SysDataDictMapper dictMapper;

    /**
     * 获取列表
     *
     * @param dto SysDataDictItemDTO
     * @return ApiResponse
     */
    public ApiResponse getList(SysDataDictItemDTO dto) {
        if (dto.getDictId() == null) {
            return ApiResponse.error("字典ID不能为空");
        }

        // 主表条件构造器
        LambdaQueryWrapper<SysDataDictItemPO> queryWrapper = new LambdaQueryWrapper<SysDataDictItemPO>()
                .select(
                        SysDataDictItemPO::getId,
                        SysDataDictItemPO::getDictId,
                        SysDataDictItemPO::getName,
                        SysDataDictItemPO::getValue,
                        SysDataDictItemPO::getIsEnable,
                        SysDataDictItemPO::getSort,
                        SysDataDictItemPO::getMemo
                )
                .eq(SysDataDictItemPO::getDictId, dto.getDictId())
                .orderByAsc(SysDataDictItemPO::getId);

        // 查询主表
        List<SysDataDictItemVO> mainList = mapper.selectList(queryWrapper).stream()
                .map(SysDataDictItemVO::new).toList();
        return ApiResponse.success(mainList);
    }

    /**
     * 添加
     *
     * @param dto SysDataDictItemDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse add(SysDataDictItemDTO dto) {
        SysDataDictItemPO po = new SysDataDictItemPO();
        po.setDictId(dto.getDictId());
        po.setName(dto.getName());
        po.setValue(dto.getValue());
        po.setIsEnable(dto.getIsEnable());
        po.setSort(dto.getSort());
        po.setExpansion(dto.getExpansion());
        po.setMemo(dto.getMemo());
        int n = mapper.insert(po);

        if (n > 0) {
            // 删除数据字典缓存
            this.deleteDictCache(dto.getDictId());
            return ApiResponse.success(new SysDataDictItemVO(po));
        }
        return ApiResponse.error("操作失败");
    }

    /**
     * 修改
     *
     * @param dto SysDataDictItemDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse update(SysDataDictItemDTO dto) {
        String backendLoginId = SysUserManager.getLoginId();
        // 校验请求参数
        if (StringUtils.isEmpty(dto.getId())) {
            return ApiResponse.error(ResponseMessage.ID_EMPTY);
        }

        int n = mapper.update(
                new LambdaUpdateWrapper<SysDataDictItemPO>()
                        .set(SysDataDictItemPO::getDictId, dto.getDictId())
                        .set(SysDataDictItemPO::getName, dto.getName())
                        .set(SysDataDictItemPO::getValue, dto.getValue())
                        .set(SysDataDictItemPO::getIsEnable, dto.getIsEnable())
                        .set(SysDataDictItemPO::getSort, dto.getSort())
                        .set(SysDataDictItemPO::getExpansion, dto.getExpansion())
                        .set(SysDataDictItemPO::getMemo, dto.getMemo())
                        .setSql("ls_update_time = now()")
                        .set(SysDataDictItemPO::getLsUpdateBy, backendLoginId)
                        .eq(SysDataDictItemPO::getId, dto.getId())
        );

        if (n > 0) {
            // 删除数据字典缓存
            this.deleteDictCache(dto.getDictId());
            return ApiResponse.success();
        }
        return ApiResponse.error("操作失败");
    }

    /**
     * 删除
     *
     * @param id id 数据标识符
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse delete(String id) {
        // 查询原来的code
        SysDataDictItemPO old = mapper.selectOne(
                new LambdaQueryWrapper<SysDataDictItemPO>()
                        .select(SysDataDictItemPO::getDictId)
                        .eq(SysDataDictItemPO::getId, id)
        );

        if (old == null) {
            return ApiResponse.error(ResponseMessage.DATA_NOT_EXIST);
        }

        int n = mapper.delete(
                new LambdaQueryWrapper<SysDataDictItemPO>()
                        .eq(SysDataDictItemPO::getId, id)
        );

        if (n > 0) {
            // 删除数据字典缓存
            this.deleteDictCache(old.getDictId());
            return ApiResponse.success();
        }
        return ApiResponse.error("操作失败");
    }

    /**
     * 删除字典缓存
     *
     * @param dictId 字典ID
     */
    private void deleteDictCache(int dictId) {
        SysDataDictPO dict = dictMapper.selectOne(
                new LambdaQueryWrapper<SysDataDictPO>()
                        .select(SysDataDictPO::getCode)
                        .eq(SysDataDictPO::getId, dictId)
                        .last("limit 1")
        );

        if (dict != null) {
            dictService.deleteCache(dict.getCode());
        }
    }
}
