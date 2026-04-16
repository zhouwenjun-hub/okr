// 统一的 OKR 数据：以人名为 key，每人的目标数组
// 对齐关系只存一份：在下级目标上用 alignedTo 指向上级目标
export const allOKRData = {
  "王一": [
    {
      id: 1,
      title: "目标 1：占据行业绝对领先地位，核心业务收入大幅增长，利润率维持行业第一",
      progress: 75,
      weight: 100,
      score: 0.6,
      keyResults: [
        { id: 1, title: "A 产品营收 8000 万元，B 产品营收 2000 万元 @郑八 @肖八", progress: 95, weight: 50.0, score: 0.8 },
        { id: 2, title: "优化营业成本结构，较上周期下降 10% @赵六", progress: 50, weight: 25.0, score: 0.3 },
        { id: 3, title: "规范公司内部审批制度，降低总部管理成本 30% @刘十", progress: 60, weight: 25.0, score: 0.5 }
      ],
      progressLog: "A 产品营收 960 万，B 产品营收 480 万，利润率环比增长 20%"
    },
    {
      id: 2,
      title: "目标 2：占领行业先机，新试点业务跑通商业模式，成为营收点",
      progress: 69,
      weight: 100,
      score: 0.5,
      keyResults: [
        { id: 1, title: "新产品达到上线标准，完成路演测试 @肖八 @袁十一", progress: 100, weight: 33.3, score: 0.8 },
        { id: 2, title: "召开产品发布会，获得媒体和市场的认可 @沈十六", progress: 100, weight: 33.3, score: 0.8 },
        { id: 3, title: "第一期使用客户数量达 100 家公司，实现营收 200 万元 @郑八", progress: 8, weight: 33.3, score: 0.1 }
      ],
      progressLog: "客户招募效果差，第一期使用客户为 8 家，暂无营收"
    },
    {
      id: 3,
      title: "目标 3：提升公司整体工作效率与人员素质，达到国际顶尖公司水平 @刘十 @赵六",
      progress: 73,
      weight: 100,
      score: 0.7,
      keyResults: [
        { id: 1, title: "公司内上线飞书办公软件，实现全场景数字化办公，员工人效提升 30% 以上", progress: 70, weight: 33.3, score: 0.8 },
        { id: 2, title: "公司内推广 OKR 理念，中高层管理全员完成培训并通过考试，对团队管理有实际帮助", progress: 100, weight: 33.3, score: 0.9 },
        { id: 3, title: "从国际顶尖企业招募的员工比例达到10%", progress: 50, weight: 33.3, score: 0.5 }
      ],
      progressLog: ""
    }
  ],
  "肖八": [
    { id: 101, title: "打造行业领先的产品矩阵，完成 3 款核心产品迭代", progress: 80, weight: 100, score: 0.7,
      alignedTo: { superiorName: "王一", objectiveTitle: "目标 1：占据行业绝对领先地位，核心业务收入大幅增长，利润率维持行业第一" },
      keyResults: [
        { title: "完成 3 款核心产品的年度迭代规划", progress: 90, weight: 33.3, score: 0.8 },
        { title: "核心产品用户满意度达 85 分以上", progress: 75, weight: 33.3, score: 0.6 },
        { title: "产品线月活用户增长 20%", progress: 70, weight: 33.4, score: 0.6 }
    ]},
    { id: 102, title: "建立高效的产品研发流程，需求交付周期缩短 30%", progress: 65, weight: 100, score: 0.5,
      keyResults: [
        { title: "需求评审周期缩短至 3 个工作日", progress: 60, weight: 50, score: 0.5 },
        { title: "产品上线准时率达 90%", progress: 70, weight: 50, score: 0.6 }
    ]},
    { id: 103, title: "完成新产品 A 的从 0 到 1 上线及路演测试", progress: 100, weight: 100, score: 0.9,
      alignedTo: { superiorName: "王一", objectiveTitle: "目标 2：占领行业先机，新试点业务跑通商业模式，成为营收点" },
      keyResults: [
        { title: "产品 A 完成内测并修复所有 P0 缺陷", progress: 100, weight: 33.3, score: 0.9 },
        { title: "完成 3 场路演测试并收集反馈", progress: 100, weight: 33.3, score: 0.9 },
        { title: "产品 A 获得首批 50 家试用客户", progress: 100, weight: 33.4, score: 0.9 }
    ]}
  ],
  "郑八": [
    { id: 201, title: "构建高可用技术架构，系统可用性达 99.9%", progress: 70, weight: 100, score: 0.6,
      keyResults: [
        { title: "核心系统可用性达 99.95%", progress: 80, weight: 33.3, score: 0.7 },
        { title: "完成全链路容灾演练", progress: 50, weight: 33.3, score: 0.4 },
        { title: "P0 故障恢复时间 < 15 分钟", progress: 65, weight: 33.4, score: 0.6 }
    ]},
    { id: 202, title: "完成新产品技术选型与架构设计，支撑业务快速迭代", progress: 85, weight: 100, score: 0.8,
      alignedTo: { superiorName: "王一", objectiveTitle: "目标 1：占据行业绝对领先地位，核心业务收入大幅增长，利润率维持行业第一" },
      keyResults: [
        { title: "完成技术选型评审文档", progress: 100, weight: 50, score: 0.9 },
        { title: "微服务架构落地，部署效率提升 40%", progress: 80, weight: 50, score: 0.7 }
    ]},
    { id: 203, title: "第一期使用客户数量达 100 家公司，实现营收 200 万元", progress: 8, weight: 100, score: 0.1,
      alignedTo: { superiorName: "王一", objectiveTitle: "目标 2：占领行业先机，新试点业务跑通商业模式，成为营收点" },
      keyResults: [
        { title: "签约客户数达 100 家", progress: 5, weight: 50, score: 0.1 },
        { title: "续费率达 80% 以上", progress: 10, weight: 50, score: 0.1 }
    ]}
  ],
  "沈十六": [
    { id: 301, title: "建立品牌影响力，行业知名度提升 50%", progress: 60, weight: 100, score: 0.5,
      keyResults: [
        { title: "行业媒体报道次数 ≥ 10 次", progress: 50, weight: 50, score: 0.4 },
        { title: "品牌搜索指数增长 50%", progress: 70, weight: 50, score: 0.6 }
    ]},
    { id: 302, title: "召开产品发布会，获得媒体和市场认可", progress: 100, weight: 100, score: 0.9,
      alignedTo: { superiorName: "王一", objectiveTitle: "目标 2：占领行业先机，新试点业务跑通商业模式，成为营收点" },
      keyResults: [
        { title: "发布会到场嘉宾 200+", progress: 100, weight: 50, score: 0.9 },
        { title: "媒体报道覆盖 50+ 家", progress: 100, weight: 50, score: 0.9 }
    ]},
    { id: 303, title: "拓展市场渠道，新签约渠道合作伙伴 20 家", progress: 45, weight: 100, score: 0.4, keyResults: [
      { title: "签约渠道合作伙伴达 20 家", progress: 40, weight: 50, score: 0.3 },
      { title: "渠道贡献营收占比达 15%", progress: 50, weight: 50, score: 0.4 }
    ]}
  ],
  "段十三": [
    { id: 401, title: "完善财务管理体系，实现全流程数字化", progress: 55, weight: 100, score: 0.5, keyResults: [
      { title: "财务流程线上化率达 90%", progress: 60, weight: 50, score: 0.5 },
      { title: "月度财务报表出具时间缩短至 3 天", progress: 50, weight: 50, score: 0.4 }
    ]},
    { id: 402, title: "优化成本结构，运营成本下降 15%", progress: 40, weight: 100, score: 0.3, keyResults: [
      { title: "运营成本同比降低 15%", progress: 35, weight: 50, score: 0.3 },
      { title: "无效支出减少 20%", progress: 45, weight: 50, score: 0.4 }
    ]}
  ],
  "赵六": [
    { id: 501, title: "优化营业成本结构，较上周期下降 10%", progress: 50, weight: 100, score: 0.4, keyResults: [
      { title: "营业成本同比下降 10%", progress: 45, weight: 50, score: 0.4 },
      { title: "供应链效率提升 15%", progress: 55, weight: 50, score: 0.5 }
    ]},
    { id: 502, title: "建立运营数据监控体系，关键指标可视化", progress: 75, weight: 100, score: 0.7, keyResults: [
      { title: "核心指标看板覆盖率 100%", progress: 80, weight: 50, score: 0.7 },
      { title: "数据异常告警响应时间 < 30 分钟", progress: 70, weight: 50, score: 0.6 }
    ]}
  ],
  "刘十": [
    { id: 601, title: "规范公司内部审批制度，降低总部管理成本 30%", progress: 60, weight: 100, score: 0.5, keyResults: [
      { title: "审批流程平均耗时减少 50%", progress: 65, weight: 50, score: 0.5 },
      { title: "总部管理成本降低 30%", progress: 55, weight: 50, score: 0.5 }
    ]},
    { id: 602, title: "推广 OKR 理念，中高层管理全员完成培训", progress: 100, weight: 100, score: 0.9,
      alignedTo: { superiorName: "王一", objectiveTitle: "目标 3：提升公司整体工作效率与人员素质，达到国际顶尖公司水平 @刘十 @赵六" },
      keyResults: [
        { title: "中高层 OKR 培训覆盖率 100%", progress: 100, weight: 50, score: 0.9 },
        { title: "OKR 填写完整率达 95%", progress: 100, weight: 50, score: 0.9 }
    ]}
  ],
  "袁十一": [
    { id: 701, title: "完成新产品从 0 到 1 研发，达到上线标准", progress: 90, weight: 100, score: 0.8, keyResults: [
      { title: "完成全部功能开发并通过测试", progress: 95, weight: 50, score: 0.9 },
      { title: "性能测试达标，P99 延迟 < 200ms", progress: 85, weight: 50, score: 0.7 }
    ]},
    { id: 702, title: "组建 10 人核心研发团队，关键岗位到岗率 100%", progress: 70, weight: 100, score: 0.6, keyResults: [
      { title: "核心研发团队规模达 10 人", progress: 60, weight: 50, score: 0.5 },
      { title: "关键岗位到岗率 100%", progress: 80, weight: 50, score: 0.7 }
    ]},
    { id: 703, title: "完成新产品核心功能研发与上线", progress: 88, weight: 100, score: 0.8,
      alignedTo: { superiorName: "肖八", objectiveTitle: "完成新产品 A 的从 0 到 1 上线及路演测试" },
      keyResults: [
        { title: "核心功能模块开发完成率 100%", progress: 95, weight: 50, score: 0.9 },
        { title: "上线后 P0 缺陷数 < 5", progress: 80, weight: 50, score: 0.7 }
    ]},
    { id: 704, title: "新产品微服务架构落地与部署优化", progress: 72, weight: 100, score: 0.7,
      alignedTo: { superiorName: "郑八", objectiveTitle: "完成新产品技术选型与架构设计，支撑业务快速迭代" },
      keyResults: [
        { title: "微服务拆分完成，部署频率提升 3 倍", progress: 70, weight: 50, score: 0.6 },
        { title: "容器化覆盖率 100%", progress: 75, weight: 50, score: 0.7 }
    ]}
  ],
  "张三": [
    { id: 801, title: "完成 3 款核心产品 UI 设计与交互优化", progress: 75, weight: 100, score: 0.7,
      alignedTo: { superiorName: "肖八", objectiveTitle: "打造行业领先的产品矩阵，完成 3 款核心产品迭代" },
      keyResults: [
        { title: "3 款产品 UI 改版设计稿交付", progress: 80, weight: 50, score: 0.7 },
        { title: "用户交互满意度达 90 分", progress: 70, weight: 50, score: 0.6 }
    ]},
    { id: 802, title: "品牌视觉升级与宣传物料设计", progress: 60, weight: 100, score: 0.5,
      alignedTo: { superiorName: "沈十六", objectiveTitle: "建立品牌影响力，行业知名度提升 50%" },
      keyResults: [
        { title: "品牌 VI 手册更新完成", progress: 70, weight: 50, score: 0.6 },
        { title: "发布会宣传物料设计交付", progress: 50, weight: 50, score: 0.4 }
    ]}
  ],
  "李四": [
    { id: 901, title: "核心产品前端性能优化，页面加载提速 40%", progress: 65, weight: 100, score: 0.6,
      alignedTo: { superiorName: "肖八", objectiveTitle: "打造行业领先的产品矩阵，完成 3 款核心产品迭代" },
      keyResults: [
        { title: "首屏加载时间 < 1.5s", progress: 60, weight: 50, score: 0.5 },
        { title: "Lighthouse 性能评分达 90+", progress: 70, weight: 50, score: 0.6 }
    ]},
    { id: 902, title: "搭建自动化测试与 CI/CD 流水线", progress: 55, weight: 100, score: 0.5,
      alignedTo: { superiorName: "肖八", objectiveTitle: "建立高效的产品研发流程，需求交付周期缩短 30%" },
      keyResults: [
        { title: "自动化测试覆盖率达 80%", progress: 50, weight: 50, score: 0.4 },
        { title: "CI/CD 流水线搭建完成，部署时间 < 10 分钟", progress: 60, weight: 50, score: 0.5 }
    ]}
  ],
  "王五": [
    { id: 1001, title: "优化核心服务稳定性，P0 故障恢复 < 15 分钟", progress: 60, weight: 100, score: 0.5,
      alignedTo: { superiorName: "郑八", objectiveTitle: "构建高可用技术架构，系统可用性达 99.9%" },
      keyResults: [
        { title: "P0 故障恢复时间 < 15 分钟", progress: 55, weight: 50, score: 0.5 },
        { title: "故障演练每月 1 次", progress: 65, weight: 50, score: 0.5 }
    ]},
    { id: 1002, title: "搭建基础设施监控与告警体系", progress: 70, weight: 100, score: 0.7,
      alignedTo: { superiorName: "郑八", objectiveTitle: "完成新产品技术选型与架构设计，支撑业务快速迭代" },
      keyResults: [
        { title: "核心服务监控覆盖率 100%", progress: 75, weight: 50, score: 0.7 },
        { title: "告警准确率达 95%", progress: 65, weight: 50, score: 0.6 }
    ]}
  ]
}
