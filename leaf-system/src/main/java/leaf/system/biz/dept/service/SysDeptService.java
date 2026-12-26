package leaf.system.biz.dept.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import leaf.system.annotate.DistributedLock;
import leaf.system.biz.dept.domain.SysDept;
import leaf.system.biz.user.domain.po.SysUserPO;
import leaf.system.biz.user.mapper.SysUserMapper;
import leaf.system.enums.DistributedLockEnum;
import leaf.system.util.base.ListUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import leaf.system.enums.CommonEnum;
import leaf.system.constant.message.ResponseMessage;
import leaf.system.model.ApiResponse;
import leaf.system.biz.dept.domain.dto.SysDeptDTO;
import leaf.system.biz.dept.domain.vo.SysDeptVO;
import leaf.system.biz.dept.domain.po.SysDeptPO;
import leaf.system.biz.dept.mapper.SysDeptMapper;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统-部门模块 服务类
 *
 * @author LiuYF
 * @since 2026-12-22
 */
@Service
public class SysDeptService {
    @Autowired
    private SysDeptMapper mapper;
    @Autowired
    private SysUserMapper userMapper;

    /**
     * 获取单个
     *
     * @param id 数据标识符
     * @return ApiResponse
     */
    public ApiResponse get(String id) {
        SysDeptPO po = mapper.selectOne(
                new LambdaQueryWrapper<SysDeptPO>()
                        .select(
                                SysDeptPO::getId,
                                SysDeptPO::getParentId,
                                SysDeptPO::getDeptName,
                                SysDeptPO::getManagerId,
                                SysDeptPO::getIsDisable,
                                SysDeptPO::getSort,
                                SysDeptPO::getMemo
                        )
                        .eq(SysDeptPO::getId, id)
                        .last("limit 1")
        );
        SysDeptVO result = new SysDeptVO(po);

        // 查询负责人用户名称
        if (po != null && po.getManagerId() != null) {
            SysUserPO user = userMapper.selectOne(
                    new LambdaQueryWrapper<SysUserPO>()
                            .select(SysUserPO::getName)
                            .eq(SysUserPO::getId, po.getManagerId())
                            .last("limit 1")
            );
            if (user != null) {
                result.setManagerName(user.getName());
            }
            
        }
        return ApiResponse.success(result);
    }

    /**
     * 获取树
     *
     * @param dto SysDeptDTO
     * @return ApiResponse
     */
    public ApiResponse getTree(SysDeptDTO dto) {
        // 查询主表
        List<SysDeptPO> list = mapper.selectList(
                new LambdaQueryWrapper<SysDeptPO>()
                        .select(
                                SysDeptPO::getId,
                                SysDeptPO::getParentId,
                                SysDeptPO::getIdPath,
                                SysDeptPO::getDeptName,
                                SysDeptPO::getManagerId,
                                SysDept::getIsDisable,
                                SysDeptPO::getSort,
                                SysDeptPO::getMemo
                        )
                        .eq(dto.getEnabled(), SysDeptPO::getIsDisable, CommonEnum.YesNo.NO.getCode())
                        .orderByAsc(SysDeptPO::getParentId, SysDeptPO::getSort,  SysDeptPO::getSort)
        );

        // 查询负责人用户名称
        List<String> managerIdList = list.stream().map(SysDeptPO::getManagerId).filter(Objects::nonNull).toList();
        Map<String, String> userNameById;

        if (!CollectionUtils.isEmpty(managerIdList)) {
            List<SysUserPO> userList = userMapper.selectList(
                    new LambdaQueryWrapper<SysUserPO>()
                            .select(SysUserPO::getId, SysUserPO::getName)
                            .in(SysUserPO::getId, managerIdList)
            );
            userNameById = userList.stream().collect(Collectors.toMap(
                    SysUserPO::getId,
                    SysUserPO::getName
            ));
        } else {
            userNameById = new HashMap<>();
        }

        List<SysDeptVO> result = list.stream()
                .map(item -> {
                    SysDeptVO vo = new SysDeptVO(item);
                    vo.setManagerName(userNameById.get(vo.getManagerId()));
                    return vo;
                }).toList();

        List<SysDeptVO> tree = ListUtil.list2Tree(result, SysDeptVO::getId, SysDeptVO::getParentId, SysDeptVO::setChildren);
        return ApiResponse.success(tree);
    }

    /**
     * 添加
     *
     * @param dto SysDeptDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    @DistributedLock(
            name = "ls-dept-change",
            waitTime = 30,
            failStrategy = DistributedLockEnum.FailStrategy.RETURN
    )
    public ApiResponse add(SysDeptDTO dto) {
        SysDeptPO po = new SysDeptPO();
        po.setParentId(dto.getParentId());
        po.setDeptName(dto.getDeptName());
        po.setManagerId(dto.getManagerId());
        po.setIsDisable(dto.getIsDisable());
        po.setSort(dto.getSort());
        po.setMemo(dto.getMemo());
        int n = mapper.insert(po);

        if (n > 0) {
            // 填充idPath
            this.updateIdPath(po.getId(), po.getParentId(), null);
            return ApiResponse.success(new SysDeptVO(po));
        }
        return ApiResponse.error("操作失败");
    }

    /**
     * 修改
     *
     * @param dto SysDeptDTO
     * @return ApiResponse
     */
    @Transactional(rollbackFor = Exception.class)
    @DistributedLock(
            name = "ls-dept-change",
            waitTime = 30,
            failStrategy = DistributedLockEnum.FailStrategy.RETURN
    )
    public ApiResponse update(SysDeptDTO dto) {
        // 校验请求参数
        if (dto.getId() == null) {
            return ApiResponse.error(ResponseMessage.ID_EMPTY);
        }

        if (dto.getId().equals(dto.getParentId())) {
            return ApiResponse.error("上级部门不能是自身");
        }

        // 1. 查询原来数据
        SysDeptPO self = mapper.selectOne(
                new LambdaQueryWrapper<SysDeptPO>()
                        .select(SysDeptPO::getId, SysDeptPO::getIdPath)
                        .eq(SysDeptPO::getId, dto.getId())
        );

        if (self == null) {
            return ApiResponse.error(ResponseMessage.DATA_NOT_EXIST);
        }

        // 2. 校验: 新上级部门不能是当前部门的子部门(防止成环)
        if (dto.getParentId() != null) {
            // 2.1. 查询上级部门
            SysDeptPO parent = mapper.selectOne(
                    new LambdaQueryWrapper<SysDeptPO>()
                            .select(SysDeptPO::getId, SysDeptPO::getIdPath)
                            .eq(SysDeptPO::getId, dto.getParentId())
            );

            if (parent == null) {
                return ApiResponse.error("上级部门不存在");
            }

            // 父部门的 idPath 若包含当前部门 id，则父部门是当前部门的子孙
            if (parent.getIdPath() != null && parent.getIdPath().contains("/" + self.getId() + "/")) {
                return ApiResponse.error("上级部门不能是自己的子部门");
            }
        }

        // 3. 修改
        int n = mapper.update(
                // 必须传 PO 才能触发修改时间的自动填充
                new SysDeptPO(),
                new LambdaUpdateWrapper<SysDeptPO>()
                        .set(SysDeptPO::getParentId, dto.getParentId())
                        .set(SysDeptPO::getDeptName, dto.getDeptName())
                        .set(SysDeptPO::getManagerId, dto.getManagerId())
                        .set(SysDeptPO::getIsDisable, dto.getIsDisable())
                        .set(SysDeptPO::getSort, dto.getSort())
                        .set(SysDeptPO::getMemo, dto.getMemo())
                        .eq(SysDeptPO::getId, dto.getId())
        );

        if (n > 0) {
            // 4. 更新当前部门以及子部门 idPath
            this.updateIdPath(dto.getId(), dto.getParentId(), self);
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
    @DistributedLock(
            name = "ls-dept-change",
            waitTime = 30,
            failStrategy = DistributedLockEnum.FailStrategy.RETURN
    )
    public ApiResponse delete(String id) {
        // 检查是否存在子部门
        Long count = mapper.selectCount(
                new LambdaQueryWrapper<SysDeptPO>()
                        .eq(SysDeptPO::getParentId, id)
        );

        if (count > 0) {
            return ApiResponse.error("当前部门存在下级部门，无法删除");
        }

        int n = mapper.delete(
                new LambdaQueryWrapper<SysDeptPO>()
                        .eq(SysDeptPO::getId, id)
        );
        return n > 0 ? ApiResponse.success() : ApiResponse.error("操作失败");
    }

    /**
     * 更新idPath(含子孙级联)
     *
     * @param id ID
     * @param parentId 父ID
     */
    private void updateIdPath(String id, String parentId, SysDeptPO self) {
        // 1. 计算当前节点新的 idPath
        String newIdPath = this.buildIdPath(id, parentId);

        // 2. 修改idPath
        mapper.update(
                new LambdaUpdateWrapper<SysDeptPO>()
                        .set(SysDeptPO::getIdPath, newIdPath)
                        .eq(SysDeptPO::getId, id)
        );

        // 3. 级联更新子孙：把旧前缀替换为新前缀
        String oldIdPath = self == null ? null : self.getIdPath();

        if (oldIdPath != null && !oldIdPath.equals(newIdPath)) {
            // 查出所有以旧路径为前缀的子孙
            List<SysDeptPO> children = mapper.selectList(
                    new LambdaQueryWrapper<SysDeptPO>()
                            .select(SysDeptPO::getId, SysDeptPO::getIdPath)
                            .likeRight(SysDeptPO::getIdPath, oldIdPath)
                            .ne(SysDeptPO::getId, id)
            );
            List<SysDeptPO> batchUpdateList = children.stream()
                    .map(child -> {
                        String childNewPath = newIdPath + child.getIdPath().substring(oldIdPath.length());
                        SysDeptPO updatePO = new SysDeptPO();
                        updatePO.setId(child.getId());
                        updatePO.setIdPath(childNewPath);
                        return updatePO;
                    }).toList();

            if (!CollectionUtils.isEmpty(batchUpdateList)) {
                mapper.batchUpdateIdPath(batchUpdateList);
            }
        }
    }

    /**
     * 构建idPath
     *
     * @param id ID
     * @param parentId 父ID
     * @return idPath
     */
    private String buildIdPath(String id, String parentId) {
        List<String> idList = new ArrayList<>();

        // 当前节点
        idList.add(id);

        // 防止异常数据导致无限循环
        Set<String> visited = new HashSet<>();
        visited.add(id);

        String currentId = parentId;

        while (currentId != null) {
            // 检查循环引用
            if (!visited.add(currentId)) {
                throw new IllegalStateException("部门层级存在循环引用");
            }

            SysDeptPO parent = mapper.selectOne(
                    new LambdaQueryWrapper<SysDeptPO>()
                            .select(
                                    SysDeptPO::getId,
                                    SysDeptPO::getParentId
                            )
                            .eq(SysDeptPO::getId, currentId)
                            .last("limit 1")
            );

            if (parent == null) {
                throw new IllegalStateException("上级部门不存在");
            }

            idList.add(0, parent.getId());
            currentId = parent.getParentId();
        }

        return "/" + idList.stream().map(String::valueOf).collect(Collectors.joining("/")) + "/";
    }
}
