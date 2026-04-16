// 可切换用户列表
export const switchableUsers = [
  { name: "王一", avatar: "王", role: "CEO", color: "#3370ff" },
  { name: "肖八", avatar: "肖", role: "产品总监", color: "#52c41a" },
  { name: "郑八", avatar: "郑", role: "技术总监", color: "#fa8c16" },
  { name: "沈十六", avatar: "沈", role: "市场总监", color: "#eb2f96" },
  { name: "段十三", avatar: "段", role: "财务总监", color: "#722ed1" },
  { name: "刘十", avatar: "刘", role: "行政总监", color: "#1890ff" }
]

// 所有员工信息（含不可切换的）
export const allEmployees = [
  { name: "肖八", avatar: "肖", role: "产品总监", color: "#52c41a" },
  { name: "郑八", avatar: "郑", role: "技术总监", color: "#fa8c16" },
  { name: "沈十六", avatar: "沈", role: "市场总监", color: "#eb2f96" },
  { name: "段十三", avatar: "段", role: "财务总监", color: "#722ed1" },
  { name: "赵六", avatar: "赵", role: "运营经理", color: "#13c2c2" },
  { name: "刘十", avatar: "刘", role: "行政总监", color: "#1890ff" },
  { name: "袁十一", avatar: "袁", role: "研发经理", color: "#2f54eb" },
  { name: "张三", avatar: "张", role: "设计师", color: "#fa541c" },
  { name: "李四", avatar: "李", role: "前端工程师", color: "#a0d911" },
  { name: "王五", avatar: "王", role: "后端工程师", color: "#fadb14" }
]

// 上下级关系映射
export const superiorMap = {
  "王一": null,
  "肖八": "王一",
  "郑八": "王一",
  "沈十六": "王一",
  "段十三": "王一",
  "刘十": "王一"
}

export const subordinatesMap = {
  "王一": ["肖八", "郑八", "沈十六"],
  "肖八": [],
  "郑八": [],
  "沈十六": [],
  "段十三": [],
  "刘十": []
}
