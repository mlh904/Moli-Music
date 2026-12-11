# 第十九轮操作日志

操作日志是一次性的本地诊断记录。进入设置里的“操作日志”，打开开关后做一次切页/水平滑动；操作结束点“停止并保存到文件”选一个位置，或点“停止并分享日志”选择系统分享目标。分享和保存前都会先停止采集。关闭开关即刻停止；应用重新启动时默认关闭，旧日志不自动续写。

日志格式版本为 `MOLI_OPERATION_LOG_V2`（第十九轮为 V1）。日志包含一次会话的 UTC 开始时间和相对单调时间、固定页面类别、每次已识别页面转换的起止与手指水平滑动时长、每一帧的 FrameMetrics 总耗时、相邻 vsync 间隔、超出当前刷新周期预算的零起始帧编号、系统报告丢帧回调次数，以及会话和每次转换范围内的平均/最大耗时与最大帧编号。第二十二轮起，每帧还包含 `INPUT_HANDLING_DURATION`、`ANIMATION_DURATION`、`LAYOUT_MEASURE_DURATION`、`DRAW_DURATION`、`SYNC_DURATION`、`COMMAND_ISSUE_DURATION`、`SWAP_BUFFERS_DURATION`、`GPU_DURATION`、`UNKNOWN_DELAY_DURATION` 九个阶段的原始纳秒值（导出时转换为毫秒），以及 `FIRST_DRAW_FRAME`、`VSYNC_TIMESTAMP`、`DEADLINE`、`FRAME_TIMELINE_VSYNC_ID` 可用附加字段。系统以 `UNSET`（-1）表示未测阶段时原样保留，输出为 `unmeasured`，不当作 0ms。

`SESSION` 和每个 `PAGE` 汇总都对九个阶段给出 `measured_<stage>_frames`、`avg_<stage>_ms`、`max_<stage>_ms` 和 `<stage>_share_pct`，并给出 `dominant_stage`、`dominant_stage_share_pct`。占比口径明确写为 `measured_stage_mean_ms_div_group_mean_TOTAL_DURATION_ms_x100`：先排除 `UNSET`，计算阶段有效测量帧的平均耗时，再除以同组所有帧的 `TOTAL_DURATION` 平均耗时乘 100。阶段可能相互重叠、并不相加为总耗时，不能把占比当作互斥时间账单；比例相同按固定阶段顺序取前者。组内总耗时为 0 时已测阶段占比记 0，空组或全 `UNSET` 记 `unmeasured`。详细格式见 [第二十二轮说明](../round22/README.md)。

只有原生帧指标回调到达的帧才进入记录；Android 回调的 `dropped_reports` 是帧指标报告积压数，不冒称渲染器丢帧数。`TOTAL_DURATION` 是帧整体耗时，并非“纯 Compose 绘制耗时”；超周期作为卡帧的统一诊断阈值。vsync 间隔另行输出，避免应用空闲时把长间隔误报为卡顿。

隐私：不读取、不记录、不导出 Navidrome 地址、用户名、密码、认证 token、歌名、搜索文本、媒体 ID、请求 URL、异常信息、原始导航参数或坐标。页面只从已知导航模板映射成有限枚举；未知路径只记为 `OTHER`。日志不上传、不自动写磁盘。只有用户明确点保存或分享后，才在后台格式化并写所选目标或应用私有缓存目录；分享使用不可导出的 FileProvider URI 和临时只读授权，分享副本留在应用缓存。

低开销约束：默认关闭时组合节点立即返回，没有窗口输入代理、帧指标 listener、HandlerThread、pager/nav flow 订阅、采集数组或落盘。开始一次会话时预分配 36,000 帧、512 转换和 2,048 个水平手势的有界原始类型环形数组；帧阶段也使用启动时一次性预分配的原始类型数组，帧回调没有临时数组或对象。停止/关闭后不再采集；已采集会话和数组暂留内存，以便用户保存或分享，应用重启后不保留。帧回调读取固定的 vsync 时间戳、总耗时、报告积压数和各阶段原始值，并写固定槽位；在工作线程处理，既不格式化、不构造逐帧对象、不发 Compose state，也不做文件 I/O；手势回调只比较两个坐标差并写原始数组，不消费或改写事件。容量用满后覆写最旧数据，导出保留总计与覆写数量。停止后才在线程池复制样本、计算统计和格式化。

手势时长从 `ACTION_DOWN` 到 `ACTION_UP/CANCEL`，包括达到水平识别阈值之前的按住时间；短点击和垂直滑动不会作为水平手势导出。其他横向操作可能被记录为没有页面变化关联的独立手势。页面变化若没有相邻水平手势会输出 `finger_ms=unmeasured`，不伪造手势数据。

如果同一次滑动最终没有页面变化，仍会写手势时长，但不会伪造切页；程序导航、点击导航等没有对应水平滑动的页面转换将显示 `finger_ms=unmeasured`。受系统调度影响，FrameMetrics 回调可能漏报或延迟；日志用于定位卡帧和比较切页，不代替真机视觉验收。后台、暂停状态不采集，恢复后同一日志会话继续。

离线 JVM 核心覆盖开关关闭后的拒绝路径、切页/手势关联、平均/最大/卡帧索引、刷新周期边界、空记录、有限环覆写、重叠帧窗口、无效/丢弃回调、并发写入、固定路由白名单与隐私字段扫描。Android 窗口触摸代理、系统 FrameMetrics、SAF 文件选择器和分享接收器需要真机操作验证；未连接设备时结果记“未测得”。
