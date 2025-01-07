package scip.permission.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import scip.base.ActionResult;
import scip.base.Pagination;
import scip.base.vo.ListVO;
import scip.base.vo.PaginationVO;
import scip.constant.MsgCode;
import scip.permission.OrganizeAdminTratorApi;
import scip.permission.RoleApi;
import scip.permission.constant.PermissionConst;
import scip.permission.entity.OrganizeAdministratorEntity;
import scip.permission.entity.OrganizeEntity;
import scip.permission.entity.RoleEntity;
import scip.permission.model.organize.OrganizeModel;
import scip.permission.model.organizeadministrator.OrganizeAdminIsTratorCrForm;
import scip.permission.model.organizeadministrator.OrganizeAdministratorCrModel;
import scip.permission.model.organizeadministrator.OrganizeAdministratorListVo;
import scip.permission.model.organizeadministrator.OrganizeAdministratorSelectorModel;
import scip.permission.model.organizeadministrator.OrganizeAdministratorSelectorVO;
import scip.permission.service.OrganizeAdministratorService;
import scip.permission.service.OrganizeService;
import scip.util.JsonUtil;
import scip.util.StringUtil;
import scip.util.UserProvider;
import scip.util.treeutil.SumTree;
import scip.util.treeutil.newtreeutil.TreeDotUtils;

import javax.validation.Valid;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 机构分级管理员
 *
 * @author scip
 * @版本： V1.0.0
 * @版权： scip
 * @作者： scip
 * @日期： 2021-08-30 10:30:04
 */
@Api(tags = "机构分级管理员", value = "organizeAdminIsTrator")
@Slf4j
@RestController
@RequestMapping("/organizeAdminIsTrator")
public class OrganizeAdministratorController  implements OrganizeAdminTratorApi {

	@Autowired
	private OrganizeAdministratorService organizeAdminIsTratorService;
	@Autowired
	private OrganizeService organizeService;
	@Autowired
	private UserProvider userProvider;
	@Autowired
	private RoleApi roleApi;

	@ApiOperation("获取分级管理员列表")
	@GetMapping
	public ActionResult list(Pagination pagination) {
		List<OrganizeAdministratorListVo> list = organizeAdminIsTratorService.getList(pagination);
		PaginationVO paginationVO = JsonUtil.getJsonToBean(pagination, PaginationVO.class);
		return ActionResult.page(list, paginationVO);
	}

	@ApiOperation("保存分级管理员")
	@PostMapping
	public ActionResult save(@RequestBody @Valid OrganizeAdminIsTratorCrForm organizeAdminIsTratorCrForm) {
		if (UserProvider.getLoginUserId().equals(organizeAdminIsTratorCrForm.getUserId())) {
			return ActionResult.fail("无法设置当前用户操作权限");
		}
		List<OrganizeAdministratorCrModel> list = new ArrayList<>(16);
		// 递归得到所有的数组
		getOrganizeAdminIsTratorModel(list, organizeAdminIsTratorCrForm.getOrgAdminModel());
//        // 处理转好的数据
//        getRealList(list);
		// 手动设置userId
		List<OrganizeAdministratorEntity> jsonToList = JsonUtil.getJsonToList(list, OrganizeAdministratorEntity.class);
		jsonToList.forEach(t -> t.setUserId(organizeAdminIsTratorCrForm.getUserId()));
		// 创建数据
		jsonToList.forEach(t -> organizeAdminIsTratorService.create(t));
		return ActionResult.success("保存成功");
	}

//    /**
//     * 对数据进行二次处理，处理子集权限
//     *
//     * @param list
//     */
//    private void getRealList(List<OrganizeAdministratorCrModel> list) {
//        // 定义一个list用来处理数据
//        List<OrganizeAdministratorCrModel> crModelList = new ArrayList<>(list);
//        // 有子集权限的需要给子集赋值
//        list.forEach(t -> {
//            // 做一个标记用来判断 查看--select 添加--add 编辑--edit 删除--delete
//            // 如果有子集查看权限
//            if (t.getSubLayerSelect() == 1) {
//                String flag = "_select_";
//                if (t.getSubLayerAdd() == 1) {
//                    flag += "_add_";
//                }
//                if (t.getSubLayerEdit() == 1) {
//                    flag += "_edit_";
//                }
//                if (t.getSubLayerDelete() == 1) {
//                    flag += "_delete_";
//                }
//                // 得到所有子集id
//                List<String> underOrganizations = organizeService.getUnderOrganizations(t.getOrganizeId());
//                String finalFlag = flag;
//                underOrganizations.forEach(un -> {
//                    OrganizeAdministratorCrModel organizeAdministratorCrModel = crModelList.stream().filter(crModel -> crModel.getOrganizeId().equals(un)).findFirst().orElse(null);
//                    if (organizeAdministratorCrModel != null) {
////                        if (finalFlag.contains("select")) {
//                        organizeAdministratorCrModel.setThisLayerSelect(1);
////                        }
//                        if (finalFlag.contains("add")) {
//                            organizeAdministratorCrModel.setThisLayerAdd(1);
//                        }
//                        if (finalFlag.contains("edit")) {
//                            organizeAdministratorCrModel.setThisLayerEdit(1);
//                        }
//                        if (finalFlag.contains("delete")) {
//                            organizeAdministratorCrModel.setThisLayerDelete(1);
//                        }
//                    }
//                });
//            }
//        });
//
//    }

	/**
	 * 获取
	 *
	 * @param list
	 * @param jsonToList
	 */
	private void getOrganizeAdminIsTratorModel(List<OrganizeAdministratorCrModel> list, List<OrganizeAdministratorCrModel> jsonToList) {
		if (jsonToList != null) {
			jsonToList.forEach(t -> {
				OrganizeAdministratorCrModel vo = JsonUtil.getJsonToBean(t, OrganizeAdministratorCrModel.class);
				vo.setChildren(null);
				if (vo.getThisLayerSelect() != null && (vo.getThisLayerSelect() == 2 || vo.getThisLayerSelect() == 1)) {
					vo.setThisLayerSelect(1);
					if (vo.getThisLayerAdd() != null && (vo.getThisLayerAdd() == 2 || vo.getThisLayerAdd() == 1)) {
						vo.setThisLayerAdd(1);
					}
					if (vo.getThisLayerEdit() != null && (vo.getThisLayerEdit() == 2 || vo.getThisLayerEdit() == 1)) {
						vo.setThisLayerEdit(1);
					}
					if (vo.getThisLayerDelete() != null && (vo.getThisLayerDelete() == 2 || vo.getThisLayerDelete() == 1)) {
						vo.setThisLayerDelete(1);
					}
				}
				else if (vo.getThisLayerSelect() == null || vo.getThisLayerSelect() == 0 || vo.getThisLayerSelect() == 3) {
					vo.setThisLayerSelect(0);
					vo.setThisLayerAdd(0);
					vo.setThisLayerEdit(0);
					vo.setThisLayerDelete(0);
				}
				if (vo.getSubLayerSelect() != null && (vo.getSubLayerSelect() == 2 || vo.getSubLayerSelect() == 1)) {
					vo.setSubLayerSelect(1);
					if (vo.getSubLayerAdd() != null && (vo.getSubLayerAdd() == 2 || vo.getSubLayerAdd() == 1)) {
						vo.setSubLayerAdd(1);
					}
					if (vo.getSubLayerEdit() != null && (vo.getSubLayerEdit() == 2 || vo.getSubLayerEdit() == 1)) {
						vo.setSubLayerEdit(1);
					}
					if (vo.getSubLayerDelete() != null && (vo.getSubLayerDelete() == 2 || vo.getSubLayerDelete() == 1)) {
						vo.setSubLayerDelete(1);
					}
				}
				else if (vo.getSubLayerSelect() == null || vo.getSubLayerSelect() == 0 || vo.getSubLayerSelect() == 3) {
					vo.setSubLayerSelect(0);
					vo.setSubLayerAdd(0);
					vo.setSubLayerEdit(0);
					vo.setSubLayerDelete(0);
				}
		     	Boolean thisLayer=	vo.getThisLayerAdd()==0 && vo.getThisLayerDelete()==0&& vo.getThisLayerEdit()==0&& vo.getThisLayerSelect()==0;
				Boolean subLayer=	vo.getSubLayerAdd()==0 && vo.getSubLayerEdit()==0&& vo.getSubLayerSelect()==0&& vo.getSubLayerDelete()==0;
				if(!thisLayer&&!subLayer) {
					list.add(vo);
				}
				getOrganizeAdminIsTratorModel(list, t.getChildren());
			});
		}
	}

	/**
	 * 删除二级管理员
	 *
	 * @param userId 主键值
	 * @return
	 */
	@ApiOperation("删除二级管理员")
	@GetMapping("/Delete/{id}")
	public ActionResult delete(@PathVariable("id") String userId) {
		organizeAdminIsTratorService.deleteByUserId(userId);
		return ActionResult.success(MsgCode.SU003.get());
	}

	/**
	 * 获取组织下拉框列表
	 *
	 * @return
	 */
	@ApiOperation("获取组织下拉框列表")
	@GetMapping("/Selector")
	public ActionResult getSelector(String userId) {
		// 存储组织集合
		List<OrganizeEntity> organizeList = organizeService.getList();
		// 获取所有组织
		List<OrganizeAdministratorSelectorModel> selectorModels = JsonUtil.getJsonToList(organizeList, OrganizeAdministratorSelectorModel.class);
		boolean isAdministrator = userProvider.get().getIsAdministrator();
		Boolean isTenantAdmin =false;
	   List<String> roleIds =	userProvider.get().getRoleIds();
	   if(Objects.nonNull(roleIds)&&roleIds.size()>0) {
		   List<RoleEntity> roleEntityList = roleApi.getListByIds(roleIds);
		   if(Objects.nonNull(roleEntityList)&&roleEntityList.size()>0) {
			   isTenantAdmin = roleEntityList.stream().anyMatch(v -> v.getEnCode().equals("TENANTADMIN"));
		   }
	   }
		if (isAdministrator||isTenantAdmin) {
			selectorModels.forEach(t -> {
				// 设置组织id
				t.setOrganizeId(t.getId());
				t.setThisLayerAdd(0);
				t.setThisLayerEdit(0);
				t.setThisLayerDelete(0);
				t.setThisLayerSelect(0);
				t.setSubLayerAdd(0);
				t.setSubLayerEdit(0);
				t.setSubLayerDelete(0);
				t.setSubLayerSelect(0);
			});
		}
		else {
			List<OrganizeAdministratorEntity> organizeAdministratorEntity = organizeAdminIsTratorService.getOrganizeAdministratorEntity(UserProvider.getLoginUserId());
			List<OrganizeAdministratorEntity> organizeAdministratorEntitys = new ArrayList<>(organizeAdministratorEntity);
			// 处理子组织权限
			organizeAdministratorEntitys.forEach(t -> {
				if (t.getSubLayerSelect() != null && t.getSubLayerSelect() == 1) {
					// 得到组织id
					List<String> underOrganizations = organizeService.getUnderOrganizations(t.getOrganizeId());
					underOrganizations.forEach(uo -> {
						OrganizeAdministratorEntity organizeAdministratorEntity1 = organizeAdministratorEntity.stream().filter(oae -> uo.equals(oae.getOrganizeId())).findFirst().orElse(null);
						if (organizeAdministratorEntity1 != null) {
							organizeAdministratorEntity1.setThisLayerSelect(1);
							organizeAdministratorEntity1.setSubLayerSelect(1);
						}
					});
					if (t.getSubLayerAdd() != null && t.getSubLayerAdd() == 1) {
						underOrganizations.forEach(uo -> {
							OrganizeAdministratorEntity organizeAdministratorEntity1 = organizeAdministratorEntity.stream().filter(oae -> uo.equals(oae.getOrganizeId())).findFirst().orElse(null);
							if (organizeAdministratorEntity1 != null) {
								organizeAdministratorEntity1.setThisLayerAdd(1);
								organizeAdministratorEntity1.setSubLayerAdd(1);
							}
						});
					}
					if (t.getSubLayerEdit() != null && t.getSubLayerEdit() == 1) {
						underOrganizations.forEach(uo -> {
							OrganizeAdministratorEntity organizeAdministratorEntity1 = organizeAdministratorEntity.stream().filter(oae -> uo.equals(oae.getOrganizeId())).findFirst().orElse(null);
							if (organizeAdministratorEntity1 != null) {
								organizeAdministratorEntity1.setThisLayerEdit(1);
								organizeAdministratorEntity1.setSubLayerEdit(1);
							}
						});
					}
					if (t.getSubLayerDelete() != null && t.getSubLayerDelete() == 1) {
						underOrganizations.forEach(uo -> {
							OrganizeAdministratorEntity organizeAdministratorEntity1 = organizeAdministratorEntity.stream().filter(oae -> uo.equals(oae.getOrganizeId())).findFirst().orElse(null);
							if (organizeAdministratorEntity1 != null) {
								organizeAdministratorEntity1.setThisLayerDelete(1);
								organizeAdministratorEntity1.setSubLayerDelete(1);
							}
						});
					}
				}
			});

			List<OrganizeAdministratorSelectorModel> selectorModelss = new ArrayList<>(16);
			selectorModels.forEach(t -> {
				// 设置组织id
				t.setOrganizeId(t.getId());
				OrganizeAdministratorEntity administratorEntity = organizeAdministratorEntity.stream().filter(tt -> t.getOrganizeId().equals(tt.getOrganizeId())).findFirst().orElse(null);
				if (administratorEntity != null) {
					boolean flag = false;
					if (administratorEntity.getThisLayerSelect() != null && administratorEntity.getThisLayerSelect() == 1) {
						t.setThisLayerSelect(0);
						flag = true;
						if (administratorEntity.getThisLayerAdd() == 1) {
							t.setThisLayerAdd(0);
						}
						if (administratorEntity.getThisLayerEdit() == 1) {
							t.setThisLayerEdit(0);
						}
						if (administratorEntity.getThisLayerDelete() == 1) {
							t.setThisLayerDelete(0);
						}
					}
					if (administratorEntity.getSubLayerSelect()!= null && administratorEntity.getSubLayerSelect() == 1) {
						t.setSubLayerSelect(0);
						flag = true;
						if (administratorEntity.getSubLayerAdd()!= null && administratorEntity.getSubLayerAdd() == 1) {
							t.setSubLayerAdd(0);
						}
						if (administratorEntity.getSubLayerEdit()!= null && administratorEntity.getSubLayerEdit() == 1) {
							t.setSubLayerEdit(0);
						}
						if (administratorEntity.getSubLayerDelete()!= null && administratorEntity.getSubLayerDelete() == 1) {
							t.setSubLayerDelete(0);
						}
					}
					if (flag) {
						selectorModelss.add(t);
					}
				}
			});
			selectorModels = selectorModelss;
		}
		// 判断是否为空
		if (StringUtil.isNotEmpty(userId)) {
			List<OrganizeAdministratorEntity> organizeAdministratorEntity = organizeAdminIsTratorService.getOrganizeAdministratorEntity(userId);
			// 处理子组织字段
			List<OrganizeAdministratorSelectorModel> finalSelectorModels3 = selectorModels;
			Boolean finalIsTenantAdmin = isTenantAdmin;
			organizeAdministratorEntity.forEach(t -> {
				if (!isAdministrator&&!finalIsTenantAdmin) {
					if (t.getSubLayerSelect() != null && t.getSubLayerSelect() == 1) {
						// 得到组织id
						List<String> underOrganizations = organizeService.getUnderOrganizations(t.getOrganizeId());
						// 将同样的组织id的数据先处理好
						List<OrganizeAdministratorSelectorModel> collect1 = finalSelectorModels3.stream().filter(fsm -> underOrganizations.contains(fsm.getOrganizeId())).collect(Collectors.toList());
						collect1.forEach(cl -> {
							OrganizeAdministratorSelectorModel organizeAdministratorSelectorModel = finalSelectorModels3.stream().filter(fms -> fms.getOrganizeId().equals(cl.getOrganizeId())).findFirst().orElse(null);
							if (organizeAdministratorSelectorModel != null) {
								if (organizeAdministratorSelectorModel.getThisLayerSelect() != null && organizeAdministratorSelectorModel.getThisLayerSelect() == 0) {
									organizeAdministratorSelectorModel.setThisLayerSelect(0);
								} else {
									organizeAdministratorSelectorModel.setThisLayerSelect(3);
								}
								if (organizeAdministratorSelectorModel.getSubLayerSelect() != null && organizeAdministratorSelectorModel.getSubLayerSelect() == 0) {
									organizeAdministratorSelectorModel.setSubLayerSelect(0);
								} else {
									organizeAdministratorSelectorModel.setSubLayerSelect(3);
								}
							}
						});
						// 当前模型包含组织id
						List<String> collect = underOrganizations.stream().filter(uo -> !finalSelectorModels3.stream().map(OrganizeAdministratorSelectorModel::getOrganizeId).collect(Collectors.toList()).contains(uo)).collect(Collectors.toList());
						collect.forEach(cl -> {
							OrganizeAdministratorEntity organizeAdministratorEntity1 = organizeAdministratorEntity.stream().filter(oa -> oa.getOrganizeId().equals(cl)).findFirst().orElse(null);
							if (organizeAdministratorEntity1 != null) {
								OrganizeEntity info = organizeService.getInfo(organizeAdministratorEntity1.getOrganizeId());
								OrganizeAdministratorSelectorModel organizeAdministratorSelectorModel = JsonUtil.getJsonToBean(info, OrganizeAdministratorSelectorModel.class);
								organizeAdministratorSelectorModel.setOrganizeId(organizeAdministratorEntity1.getOrganizeId());
								organizeAdministratorSelectorModel.setThisLayerSelect(3);
								organizeAdministratorSelectorModel.setSubLayerSelect(3);
								finalSelectorModels3.add(organizeAdministratorSelectorModel);
							}
						});
					}
				}
			});
			List<OrganizeAdministratorSelectorModel> finalSelectorModels = new ArrayList<>(selectorModels);
			List<OrganizeAdministratorSelectorModel> finalSelectorModels1 = new ArrayList<>(selectorModels);
			organizeAdministratorEntity.forEach(t -> {
				// 我没有他有时，需要判断此组织是否跟我所管理的组织相同，不同则需要放进去
				OrganizeAdministratorSelectorModel organizeAdministratorSelectorModel = finalSelectorModels.stream().filter(selectorModel -> selectorModel.getOrganizeId().equals(t.getOrganizeId())).findFirst().orElse(null);
				if (organizeAdministratorSelectorModel == null) {
					boolean flag = false;
					if (t.getThisLayerSelect() != null) {
						if (t.getThisLayerSelect() == 1) {
							t.setThisLayerSelect(2);
							flag = true;
							if (flag && t.getThisLayerAdd() != null && t.getThisLayerAdd() == 1) {
								t.setThisLayerAdd(2);
							} else if (t.getThisLayerAdd() != null) {
								t.setThisLayerAdd(null);
							}
							if (flag && t.getThisLayerEdit() != null && t.getThisLayerEdit() == 1) {
								t.setThisLayerEdit(2);
							} else if (t.getThisLayerEdit() != null) {
								t.setThisLayerEdit(null);
							}
							if (flag && t.getThisLayerDelete() != null && t.getThisLayerDelete() == 1) {
								t.setThisLayerDelete(2);
							} else if (t.getThisLayerDelete() != null) {
								t.setThisLayerDelete(null);
							}
						} else {
							t.setThisLayerSelect(null);
							t.setThisLayerAdd(null);
							t.setThisLayerEdit(null);
							t.setThisLayerDelete(null);
						}
					}
					boolean flag1 = false;
					if (t.getSubLayerSelect() != null) {
						if (t.getSubLayerSelect() == 1) {
							t.setSubLayerSelect(2);
							flag1 = true;
							if (flag1 && t.getSubLayerAdd() != null && t.getSubLayerAdd() == 1) {
								t.setSubLayerAdd(2);
							} else if (t.getSubLayerAdd() != null) {
								t.setSubLayerAdd(null);
							}
							if (flag1 && t.getSubLayerEdit() != null && t.getSubLayerEdit() == 1) {
								t.setSubLayerEdit(2);
							} else if (t.getSubLayerEdit() != null) {
								t.setSubLayerEdit(null);
							}
							if (flag1 && t.getSubLayerDelete() != null && t.getSubLayerDelete() == 1) {
								t.setSubLayerDelete(2);
							} else if (t.getSubLayerDelete() != null) {
								t.setSubLayerDelete(null);
							}
						} else {
							t.setSubLayerSelect(null);
							t.setSubLayerAdd(null);
							t.setSubLayerEdit(null);
							t.setSubLayerDelete(null);
						}
					}
					if (flag || flag1) {
						OrganizeAdministratorSelectorModel jsonToBean = JsonUtil.getJsonToBean(t, OrganizeAdministratorSelectorModel.class);
						OrganizeEntity info = organizeService.getInfo(t.getOrganizeId());
						if (info != null) {
							jsonToBean.setParentId(info.getParentId());
							jsonToBean.setId(info.getId());
							jsonToBean.setCategory(info.getCategory());
							jsonToBean.setIcon(PermissionConst.COMPANY.equals(info.getCategory()) ? "icon-jk icon-jk-tree-organization3" : "icon-jk icon-jk-tree-department1");
							jsonToBean.setOrganizeId(t.getOrganizeId());
							jsonToBean.setOrganizeIdTree(info.getOrganizeIdTree());
							jsonToBean.setFullName(info.getFullName());
							finalSelectorModels1.add(jsonToBean);
						}
					}
				}
			});
			organizeAdministratorEntity.forEach(t -> {
				finalSelectorModels1.forEach(fs -> {
					if (t.getOrganizeId().equals(fs.getOrganizeId())) {
						// 本层添加
						if (fs.getThisLayerAdd() != null) {
							if (fs.getThisLayerAdd() == 0) {
								if (t.getThisLayerAdd() != null) {
									if (t.getThisLayerAdd() == 1) {
										fs.setThisLayerAdd(1);
									} else {
										fs.setThisLayerAdd(0);
									}
								}
							} else if (fs.getThisLayerAdd() == 3) {
								if (t.getThisLayerAdd() != null) {
									if (t.getThisLayerAdd() == 1) {
										fs.setThisLayerAdd(1);
									} else {
										fs.setThisLayerAdd(3);
									}
								}
							} else {
								if (t.getThisLayerAdd() != null) {
									if (t.getThisLayerAdd() == 1) {
										if (isAdministrator) {
											fs.setThisLayerAdd(1);
										} else {
											fs.setThisLayerAdd(2);
										}
									}
								}
							}
						} else {
							if (t.getThisLayerAdd() != null) {
								if (t.getThisLayerAdd() == 1) {
									if (isAdministrator) {
										fs.setThisLayerAdd(1);
									} else {
										fs.setThisLayerAdd(2);
									}
								}
							}
						}
						// 本层编辑
						if (fs.getThisLayerEdit() != null) {
							if (fs.getThisLayerEdit() == 0) {
								if (t.getThisLayerEdit() != null) {
									if (t.getThisLayerEdit() == 1) {
										fs.setThisLayerEdit(1);
									} else {
										fs.setThisLayerEdit(0);
									}
								}
							} else if (fs.getThisLayerEdit() == 3) {
								if (t.getThisLayerEdit() != null) {
									if (t.getThisLayerEdit() == 1) {
										fs.setThisLayerEdit(1);
									} else {
										fs.setThisLayerEdit(3);
									}
								}
							} else {
								if (t.getThisLayerEdit() != null) {
									if (t.getThisLayerEdit() == 1) {
										if (isAdministrator) {
											fs.setThisLayerEdit(1);
										} else {
											fs.setThisLayerEdit(2);
										}
									}
								}
							}
						} else {
							if (t.getThisLayerEdit() != null) {
								if (t.getThisLayerEdit() == 1) {
									if (isAdministrator) {
										fs.setThisLayerEdit(1);
									} else {
										fs.setThisLayerEdit(2);
									}
								}
							}
						}
						// 本层删除
						if (fs.getThisLayerDelete() != null) {
							if (fs.getThisLayerDelete() == 0) {
								if (t.getThisLayerDelete() != null) {
									if (t.getThisLayerDelete() == 1) {
										fs.setThisLayerDelete(1);
									} else {
										fs.setThisLayerDelete(0);
									}
								}
							} else if (fs.getThisLayerDelete() == 3) {
								if (t.getThisLayerDelete() != null) {
									if (t.getThisLayerDelete() == 1) {
										fs.setThisLayerDelete(1);
									} else {
										fs.setThisLayerDelete(3);
									}
								}
							} else {
								if (t.getThisLayerDelete() != null) {
									if (t.getThisLayerDelete() == 1) {
										if (isAdministrator) {
											fs.setThisLayerDelete(1);
										} else {
											fs.setThisLayerDelete(2);
										}
									}
								}
							}
						} else {
							if (t.getThisLayerDelete() != null) {
								if (t.getThisLayerDelete() == 1) {
									if (isAdministrator) {
										fs.setThisLayerDelete(1);
									} else {
										fs.setThisLayerDelete(2);
									}
								}
							}
						}
						// 本层查看
						if (fs.getThisLayerSelect() != null) {
							if (fs.getThisLayerSelect() == 0) {
								if (t.getThisLayerSelect() != null) {
									if (t.getThisLayerSelect() == 1) {
										fs.setThisLayerSelect(1);
									} else {
										fs.setThisLayerSelect(0);
									}
								}
							} else if (fs.getThisLayerSelect() == 3) {
								if (t.getThisLayerSelect() != null) {
									if (t.getThisLayerSelect() == 1) {
										fs.setThisLayerSelect(1);
									} else {
										fs.setThisLayerSelect(3);
									}
								}
							} else {
								if (t.getThisLayerSelect() != null) {
									if (t.getThisLayerSelect() == 1) {
										if (isAdministrator) {
											fs.setThisLayerSelect(1);
										} else {
											fs.setThisLayerSelect(2);
										}
									}
								}
							}
						} else {
							if (t.getThisLayerSelect() != null) {
								if (t.getThisLayerSelect() == 1) {
									if (isAdministrator) {
										fs.setThisLayerSelect(1);
									} else {
										fs.setThisLayerSelect(2);
									}
								}
							}
						}
						// 子层添加
						if (fs.getSubLayerAdd() != null) {
							if (fs.getSubLayerAdd() == 0) {
								if (t.getSubLayerAdd() != null) {
									if (t.getSubLayerAdd() == 1) {
										fs.setSubLayerAdd(1);
									} else {
										fs.setSubLayerAdd(0);
									}
								}
							} else if (fs.getSubLayerAdd() == 3) {
								if (t.getSubLayerAdd() != null) {
									if (t.getSubLayerAdd() == 1) {
										fs.setSubLayerAdd(1);
									} else {
										fs.setSubLayerAdd(3);
									}
								}
							} else {
								if (t.getSubLayerAdd() != null) {
									if (t.getSubLayerAdd() == 1) {
										if (isAdministrator) {
											fs.setSubLayerAdd(1);
										} else {
											fs.setSubLayerAdd(2);
										}
									}
								}
							}
						} else {
							if (t.getSubLayerAdd() != null) {
								if (t.getSubLayerAdd() == 1) {
									if (isAdministrator) {
										fs.setSubLayerAdd(1);
									} else {
										fs.setSubLayerAdd(2);
									}
								}
							}
						}

						if (fs.getSubLayerEdit() != null) {
							if (fs.getSubLayerEdit() == 0) {
								if (t.getSubLayerEdit() != null) {
									if (t.getSubLayerEdit() == 1) {
										fs.setSubLayerEdit(1);
									} else {
										fs.setSubLayerEdit(0);
									}
								}
							} else if (fs.getSubLayerEdit() == 3) {
								if (t.getSubLayerEdit() != null) {
									if (t.getSubLayerEdit() == 1) {
										fs.setSubLayerEdit(1);
									} else {
										fs.setSubLayerEdit(3);
									}
								}
							} else {
								if (t.getSubLayerEdit() != null) {
									if (t.getSubLayerEdit() == 1) {
										if (isAdministrator) {
											fs.setSubLayerEdit(1);
										} else {
											fs.setSubLayerEdit(2);
										}
									}
								}
							}
						} else {
							if (t.getSubLayerEdit() != null) {
								if (t.getSubLayerEdit() == 1) {
									if (isAdministrator) {
										fs.setSubLayerEdit(1);
									} else {
										fs.setSubLayerEdit(2);
									}
								}
							}
						}

						if (fs.getSubLayerDelete() != null) {
							if (fs.getSubLayerDelete() == 0) {
								if (t.getSubLayerDelete() != null) {
									if (t.getSubLayerDelete() == 1) {
										fs.setSubLayerDelete(1);
									} else {
										fs.setSubLayerDelete(0);
									}
								}
							} else if (fs.getSubLayerDelete() == 3) {
								if (t.getSubLayerDelete() != null) {
									if (t.getSubLayerDelete() == 1) {
										fs.setSubLayerDelete(1);
									} else {
										fs.setSubLayerDelete(3);
									}
								}
							} else {
								if (t.getSubLayerDelete() != null) {
									if (t.getSubLayerDelete() == 1) {
										if (isAdministrator) {
											fs.setSubLayerDelete(1);
										} else {
											fs.setSubLayerDelete(2);
										}
									}
								}
							}
						} else {
							if (t.getSubLayerDelete() != null) {
								if (t.getSubLayerDelete() == 1) {
									if (isAdministrator) {
										fs.setSubLayerDelete(1);
									} else {
										fs.setSubLayerDelete(2);
									}
								}
							}
						}

						if (fs.getSubLayerSelect() != null) {
							if (fs.getSubLayerSelect() == 0) {
								if (t.getSubLayerSelect() != null) {
									if (t.getSubLayerSelect() == 1) {
										fs.setSubLayerSelect(1);
									} else {
										fs.setSubLayerSelect(0);
									}
								}
							} else if (fs.getSubLayerSelect() == 3) {
								if (t.getSubLayerSelect() != null) {
									if (t.getSubLayerSelect() == 1) {
										fs.setSubLayerSelect(1);
									} else {
										fs.setSubLayerSelect(3);
									}
								}
							} else {
								if (t.getSubLayerSelect() != null) {
									if (t.getSubLayerSelect() == 1) {
										if (isAdministrator) {
											fs.setSubLayerSelect(1);
										} else {
											fs.setSubLayerSelect(2);
										}
									}
								}
							}
						} else {
							if (t.getSubLayerSelect() != null) {
								if (t.getSubLayerSelect() == 1) {
									if (isAdministrator) {
										fs.setSubLayerSelect(1);
									} else {
										fs.setSubLayerSelect(2);
									}
								}
							}
						}


					}
				});
			});
			selectorModels = finalSelectorModels1;
		}

		// 判断断层有没有上下级关系
		List<OrganizeAdministratorSelectorModel> finalSelectorModels2 = new ArrayList<>(selectorModels);

	    List<OrganizeModel> organizes = 	JsonUtil
				.getJsonToList(organizeList, OrganizeModel.class);
		Map<String, OrganizeModel> organizeModelMap = new HashMap<>();
		organizes.forEach(x -> {
			organizeModelMap.put(x.getId(), x);
		});

		selectorModels.forEach(t -> {
			if (StringUtil.isNotEmpty(t.getOrganizeIdTree())) {
				List<String> list1 = new ArrayList<>();
				String[] split = t.getOrganizeIdTree().split(",");
				list1 = Arrays.asList(split);
				Collections.reverse(list1);
				for (String orgId : list1) {
					OrganizeAdministratorSelectorModel organizeEntity1 = finalSelectorModels2.stream().filter(organizeEntity -> organizeEntity.getId().equals(orgId)).findFirst().orElse(null);
					if (organizeEntity1 != null && !organizeEntity1.getId().equals(t.getId())) {
						t.setParentId(organizeEntity1.getId());
						String[] split1 = t.getOrganizeIdTree().split(organizeEntity1.getId());
						if (split1.length > 1) {
							t.setFullName(organizeService.getFullNameByOrgIdTree(split1[1], "/",organizeModelMap));
						}
						break;
					}
				}
			}
		});
		selectorModels.forEach(t -> t.setIcon(StringUtil.isNotEmpty(t.getCategory()) ? "company".equals(t.getCategory()) ? "icon-jk icon-jk-tree-organization3" : "icon-jk icon-jk-tree-department1" : ""));
		List<SumTree<OrganizeAdministratorSelectorModel>> trees = TreeDotUtils.convertListToTreeDot(selectorModels);
		List<OrganizeAdministratorSelectorVO> listVO = JsonUtil.getJsonToList(trees, OrganizeAdministratorSelectorVO.class);
		listVO.forEach(t -> {
			t.setFullName(organizeService.getFullNameByOrgIdTree(t.getOrganizeIdTree(), "/",organizeModelMap));
		});
		ListVO<OrganizeAdministratorSelectorVO> vo = new ListVO<>();
		vo.setList(listVO);
		return ActionResult.success(vo);
	}

	@Override
	public OrganizeAdministratorEntity getUserId(String userId, String organizeId) {
		return null;
	}

	@Override
	public List<OrganizeAdministratorEntity> getOrganizeAdminIsTratorEntity(String userId) {
		return null;
	}

	@Override
	@GetMapping("/getListByUserID/{userId}")
	public List<OrganizeAdministratorEntity> getListByUserID(@PathVariable("userId")String userID) {
		return organizeAdminIsTratorService.getListByUserID(userID);
	}

//	/**
//	 *
//	 * @return
//	 */
//	@ApiOperation("拉取机构分级管理")
//	@GetMapping("/{organizeId}")
//	public ActionResult info(@PathVariable("organizeId") String organizeId) throws DataException{
//		OrganizeAdministratorEntity entity = organizeAdminIsTratorService.getInfoByOrganizeId(organizeId);
//		if(entity!=null){
//			OrganizeAdminIsTratorInfoVo vo = JsonUtilEx.getJsonToBeanEx(entity, OrganizeAdminIsTratorInfoVo.class);
//			return ActionResult.success(vo);
//		}else{
//			return ActionResult.success(entity);
//		}
//	}
//
//	/**
//	 * 创建
//	 *
//	 * @param organizeAdminIsTratorCrForm
//	 * @return
//	 */
//	@OrganizeAdminIsTrator
//	@ApiOperation("新建机构分级管理员")
//	@PostMapping
//	public ActionResult create(@RequestBody @Valid OrganizeAdminIsTratorCrForm organizeAdminIsTratorCrForm) {
//		OrganizeAdministratorEntity entity = JsonUtil.getJsonToBean(organizeAdminIsTratorCrForm, OrganizeAdministratorEntity.class);
//		entity.setId(RandomUtil.uuId());
//		organizeAdminIsTratorService.create(entity);
//		return ActionResult.success(MsgCode.SU001.get());
//	}
//
//	/**
//	 * 更新组织
//	 *
//	 * @param organizeId                          主键值
//	 * @param organizeAdminIsTratorCrForm 实体对象
//	 * @return
//	 */
//	@OrganizeAdminIsTrator
//	@ApiOperation("更新机构分级管理")
//	@PostMapping("/{organizeId}")
//	public ActionResult update(@PathVariable("organizeId") String organizeId, @RequestBody @Valid OrganizeAdminIsTratorCrForm organizeAdminIsTratorCrForm) {
//
//		OrganizeAdministratorEntity entity = JsonUtil.getJsonToBean(organizeAdminIsTratorCrForm, OrganizeAdministratorEntity.class);
//
//		//查看是否存在
//		OrganizeAdministratorEntity getEntity = organizeAdminIsTratorService.getInfoByOrganizeId(organizeId);
//		if(getEntity == null){
//			entity.setId(RandomUtil.uuId());
//			organizeAdminIsTratorService.create(entity);
//			return ActionResult.success(MsgCode.SU004.get());
//		}
//
//		boolean flag = organizeAdminIsTratorService.update(organizeId, entity);
//		if (flag == false) {
//			return ActionResult.fail(MsgCode.FA002.get());
//		}
//		return ActionResult.success(MsgCode.SU004.get());
//	}
//
//	/**
//	 * 删除组织
//	 *
//	 * @param id 主键值
//	 * @return
//	 */
//	@ApiOperation("删除机构分级管理")
//	@GetMapping("/Delete/{id}")
//	public ActionResult delete(@PathVariable("id") String id) {
//		OrganizeAdministratorEntity organizeAdminIsTratorEntity = organizeAdminIsTratorService.getInfoByOrganizeId(id);
//		if (organizeAdminIsTratorEntity != null) {
//			organizeAdminIsTratorService.delete(organizeAdminIsTratorEntity);
//			return ActionResult.success(MsgCode.SU003.get());
//		} else {
//			return ActionResult.fail("查无此记录");
//		}
//	}


//	List<OrganizeEntity> allList = organizeService.getList();
//	List<OrganizeEntity> list = allList.stream().filter(t -> "1".equals(String.valueOf(t.getEnabledMark()))).collect(Collectors.toList());
//	List<OrganizeAdministratorModel> models = JsonUtil.getJsonToList(list, OrganizeAdministratorModel.class);
//	// 当前用户组织权限
//		if (!userProvider.get().getIsAdministrator()) {
//		List<OrganizeAdministratorEntity> organizeAdministratorEntity = organizeAdminIsTratorService.getOrganizeAdministratorEntity(userProvider.get().getUserId());
//		// 有查看权限的都显示
//		Set<String> orgId = new HashSet<>(16);
//		// 判断自己是哪些组织的管理员
//		organizeAdministratorEntity.stream().forEach(t-> {
//			if (t != null) {
//				if ("1".equals(String.valueOf(t.getThisLayerAdd())) || t.getThisLayerEdit() == 1 || t.getThisLayerDelete() == 1 || t.getThisLayerSelect() == 1) {
//					orgId.add(t.getOrganizeId());
//				}
//				if (t.getSubLayerAdd() == 1 || t.getSubLayerEdit() == 1 || t.getSubLayerDelete() == 1 || t.getSubLayerSelect() == 1) {
//					List<String> underOrganizations = organizeService.getUnderOrganizations(t.getOrganizeId());
//					orgId.addAll(underOrganizations);
//				}
//			}
//		});
//		// 取交集
//		models = models.stream().filter(x -> orgId.contains(x.getId())).collect(Collectors.toList());
//	}
//		for (OrganizeAdministratorModel model : models) {
//		if ("department".equals(model.getType())) {
//			model.setIcon("icon-jk icon-jk-tree-department1");
//		} else {
//			model.setIcon("icon-jk icon-jk-tree-organization3");
//		}
//		// 权限分配
//		if (StringUtil.isNotEmpty(userId)) {
//			OrganizeAdministratorEntity organizeAdministratorEntity = organizeAdminIsTratorService.getOne(userId, model.getId());
//			if (organizeAdministratorEntity != null) {
//				model.setThisLayerAdd(organizeAdministratorEntity.getThisLayerAdd());
//				model.setThisLayerEdit(organizeAdministratorEntity.getThisLayerEdit());
//				model.setThisLayerDelete(organizeAdministratorEntity.getThisLayerDelete());
//				model.setThisLayerSelect(organizeAdministratorEntity.getThisLayerSelect());
//				model.setSubLayerAdd(organizeAdministratorEntity.getSubLayerAdd());
//				model.setSubLayerEdit(organizeAdministratorEntity.getSubLayerEdit());
//				model.setSubLayerDelete(organizeAdministratorEntity.getSubLayerDelete());
//				model.setSubLayerSelect(organizeAdministratorEntity.getSubLayerSelect());
//			}
//		}
//	}
//	List<SumTree<OrganizeAdministratorModel>> trees = TreeDotUtils.convertListToTreeDot(models);
//	List<OrganizeAdministratorTreeVO> listVO = JsonUtil.getJsonToList(trees, OrganizeAdministratorTreeVO.class);
//	//		//将子节点全部删除
////		Iterator<OrganizeAdministratorTreeVO> iterator = listVO.iterator();
////		while (iterator.hasNext()) {
////			OrganizeAdministratorTreeVO organizeAdministratorTreeVO = iterator.next();
////			if (!"-1".equals(organizeAdministratorTreeVO.getParentId())) {
////				iterator.remove();
////			}
////		}
//	ListVO vo = new ListVO();
//		vo.setList(listVO);
//		return ActionResult.success(vo);
}
