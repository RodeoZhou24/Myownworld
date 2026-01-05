# 🌍 BYOW - Build Your Own World

> CS61B 课程项目 - 基于伪随机数的2D世界生成引擎与探索游戏

## 📖 项目简介

这是一个完全由 Java 实现的2D随机世界生成器和探索游戏。玩家可以通过种子(Seed)生成独特的游戏世界，在花园中探索，并通过梯子进入神秘的地下城。

## ✨ 核心技术亮点

### 1. 程序化世界生成 (Procedural World Generation)

- **基于种子的确定性随机生成**: 相同种子始终生成相同世界，保证游戏可重现性
- **BSP-like 区域划分算法**: 使用改进的空间划分算法生成不重叠的房间区域
- **Prim 最小生成树连接**: 使用 Prim 算法确保所有房间连通，同时保持走廊数量最优
- **额外随机连接**: 在最小生成树基础上添加随机走廊，增加地图复杂度和探索性

```java
// 核心算法：使用优先队列实现 Prim MST
PriorityQueue<Edge> pq = new PriorityQueue<>(Comparator.comparingInt(e -> e.dist));
while (!pq.isEmpty()) {
    Edge e = pq.poll();
    if (visited[e.a] && visited[e.b]) continue;
    // 连接新区域...
}
```

### 2. 双层世界架构

- **主世界 (Garden)**: 随机生成的花园地图，包含多个房间和走廊
- **地下城 (Dungeon)**: 通过梯子进入的独立子世界，每个梯子对应唯一的地下城
- **世界缓存机制**: 使用 HashMap 缓存已访问的地下城，避免重复生成

```java
private static HashMap<String, TETile[][]> dungeonMap = new HashMap<>();
```

### 3. 游戏状态持久化

- **存档系统**: 支持 `:Q` 快捷键保存并退出
- **历史回放**: 通过记录玩家移动历史实现存档加载时的状态恢复
- **确定性重建**: 利用种子 + 操作历史完美重建游戏状态

### 4. 自定义瓦片渲染引擎

- **基于 StdDraw 的渲染器**: 高效的2D瓦片渲染
- **Unicode 字符图形**: 使用 Unicode 符号实现视觉效果
- **HUD 系统**: 实时显示鼠标悬停位置的瓦片信息

### 5. 音频系统

- **场景音乐切换**: 花园和地下城使用不同背景音乐
- **音量控制**: 支持音乐开关和音量调节
- **无缝切换**: 场景转换时平滑过渡音乐

## 🎮 游戏操作

| 按键 | 功能 |
|------|------|
| `N` | 新游戏 |
| `L` | 加载存档 |
| `W/A/S/D` | 移动角色 |
| `:Q` | 保存并退出 |
| `M` | 开关音乐 |

## 🏗️ 项目结构

```
proj3/src/
├── core/
│   ├── Main.java          # 游戏主循环、UI、音频管理
│   ├── World.java         # 主世界生成算法
│   └── WorldGenerator.java # 地下城生成器
├── tileengine/
│   ├── TERenderer.java    # 瓦片渲染引擎
│   ├── TETile.java        # 瓦片对象定义
│   └── Tileset.java       # 瓦片类型集合
└── utils/
    └── RandomUtils.java   # 随机数工具类
```

## 🔧 技术栈

- **语言**: Java
- **图形库**: Princeton StdDraw
- **音频**: Java Sound API (javax.sound.sampled)
- **算法**: Prim MST, 空间划分, 伪随机数生成

## 🚀 运行方式

```bash
# 编译
javac -cp ".:algs4.jar" proj3/src/core/*.java proj3/src/tileengine/*.java proj3/src/utils/*.java

# 运行
java -cp ".:algs4.jar:proj3/src" core.Main
```

## 📸 游戏截图

游戏包含两种场景：
- 🌿 **花园世界**: 绿色田野、黄色灌木丛、神秘梯子
- 🏰 **地下城**: 灰色地板、红色墙壁、返回梯子

## 🎯 算法复杂度

| 操作 | 时间复杂度 |
|------|-----------|
| 世界生成 | O(n²) |
| 房间连接 (Prim) | O(E log V) |
| 存档加载 | O(m) (m = 历史长度) |

## 📝 设计亮点

1. **可重现性**: 种子系统确保相同输入产生相同输出
2. **模块化设计**: 渲染、世界生成、游戏逻辑分离
3. **内存优化**: 地下城按需生成并缓存
4. **用户体验**: 平滑的音乐切换和直观的 HUD

---

*本项目为 UC Berkeley CS61B 数据结构课程 Project 3 作业*
