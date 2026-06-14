/**
 * ECharts 按需引入 — 只引入需要的图表类型和组件
 * 比全量引入 echarts 减少约 60% 的包体积
 */
import * as echarts from 'echarts/core'

// 引入图表类型
import { BarChart, LineChart, PieChart } from 'echarts/charts'

// 引入组件
import {
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent,
  ToolboxComponent,
  DataZoomComponent
} from 'echarts/components'

// 引入 Canvas 渲染器
import { CanvasRenderer } from 'echarts/renderers'

// 注册
echarts.use([
  BarChart,
  LineChart,
  PieChart,
  TitleComponent,
  TooltipComponent,
  LegendComponent,
  GridComponent,
  ToolboxComponent,
  DataZoomComponent,
  CanvasRenderer
])

export default echarts
