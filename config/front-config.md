# 前端配置文件 front.json 说明
## json总览

```
{
    "app": "guanghe", // app配置，目前主要用于切换logo，可用参数：guanghe, envision
    "pageConfig": { // 页面配置
        "exposePageIds": [ // 前端可展示页面配置（id），页面候选项见id表
            "home",
            "data_quality_analysis"
        ],
        "home": { // 首页
            "timerInterval": 3600000, // 界面数据请求间隔
            "colors": [ // 颜色和数据区间对应配置
                {
                    "color": "#1BA66B", 
                    "range": [
                        85,
                        100
                    ]
                },
                ...
            ]
        }
    },
    "map": { // 地图相关配置
        "options": { // 针对不同地图进行额外配置
            "HNQY": { // 区域别名
                "zoom": 1.1, // 地图缩放
                "top": "10%", // 上下左右间距
                "left": "10%",
                "right": "10%",
                "buttom": "10%",
            }
        },
        "geo": { // 省份和区域别名对应
            "ANQY": ["AnHui"]
            ...
        }
    }
}
```
## 页面id表
| id                    | 页面         |
| --------------------- | ------------ |
| home                  | 数据质量首页 |
| data_quality_analysis | 数据质量分析 |
| data_quality_report   | 质量报表     |
| fault_deal            | 故障处理     |
| data_compare          | 数据对比     |
| ip_config             | IP配置       |
