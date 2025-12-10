<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <!-- 高级查询区域 -->
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>删除</a-menu-item>
        </a-menu>
        <a-button style="margin-left: 8px"> 批量操作 <a-icon type="down" /></a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class="ant-alert ant-alert-info" style="margin-bottom: 16px;">
        <i class="anticon anticon-info-circle ant-alert-icon"></i> 已选择 <a style="font-weight: 600">{{ selectedRowKeys.length }}</a>项
        <a style="margin-left: 24px" @click="onClearSelected">清空</a>
      </div>

      <a-table
        ref="table"
        size="middle"
        :scroll="{x:true}"
        bordered
        rowKey="id"
        :columns="columns"
        :dataSource="dataSource"
        :pagination="ipagination"
        :loading="loading"
        :rowSelection="{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}"
        class="j-table-force-nowrap"
        @change="handleTableChange">

        <template slot="htmlSlot" slot-scope="text">
          <div v-html="text"></div>
        </template>
        <template slot="imgSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无图片</span>
          <img v-else :src="getImgView(text)" height="25px" alt="" style="max-width:80px;font-size: 12px;font-style: italic;"/>
        </template>
        <template slot="fileSlot" slot-scope="text">
          <span v-if="!text" style="font-size: 12px;font-style: italic;">无文件</span>
          <a-button
            v-else
            :ghost="true"
            type="primary"
            icon="download"
            size="small"
            @click="downloadFile(text)">
            下载
          </a-button>
        </template>

        <span slot="action" slot-scope="text, record">
          <a @click="handleEdit(record)">编辑</a>

          <a-divider type="vertical" />
          <a-dropdown>
            <a class="ant-dropdown-link">更多 <a-icon type="down" /></a>
            <a-menu slot="overlay">
              <a-menu-item>
                <a @click="handleDetail(record)">详情</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)">
                  <a>删除</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>

      </a-table>
    </div>

    <report-info-modal ref="modalForm" @ok="modalFormOk"></report-info-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import ReportInfoModal from './modules/ReportInfoModal'

  export default {
    name: 'ReportInfoList',
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      ReportInfoModal
    },
    data () {
      return {
        description: '付款报告管理页面',
        // 表头
        columns: [
          {
            title: '#',
            dataIndex: '',
            key:'rowIndex',
            width:60,
            align:"center",
            customRender:function (t,r,index) {
              return parseInt(index)+1;
            }
          },
          {
            title:'结算id',
            align:"center",
            dataIndex: 'settlementId'
          },
          {
            title:'类型',
            align:"center",
            dataIndex: 'type'
          },
          {
            title:'订单id',
            align:"center",
            dataIndex: 'orderId'
          },
          {
            title:'sku',
            align:"center",
            dataIndex: 'sku'
          },
          {
            title:'描述',
            align:"center",
            dataIndex: 'description'
          },
          {
            title:'数量',
            align:"center",
            dataIndex: 'quantity'
          },
          {
            title:'商铺',
            align:"center",
            dataIndex: 'marketplace'
          },
          {
            title:'实现',
            align:"center",
            dataIndex: 'fulfilment'
          },
          {
            title:'订单城市',
            align:"center",
            dataIndex: 'orderCity'
          },
          {
            title:'订单状态',
            align:"center",
            dataIndex: 'orderState'
          },
          {
            title:'订单邮政',
            align:"center",
            dataIndex: 'orderPostal'
          },
          {
            title:'税收征收模式',
            align:"center",
            dataIndex: 'taxCollectionModel'
          },
          {
            title:'产品价格',
            align:"center",
            dataIndex: 'productSales'
          },
          {
            title:'产品销售税',
            align:"center",
            dataIndex: 'productSalesTax'
          },
          {
            title:'邮资学分',
            align:"center",
            dataIndex: 'postageCredits'
          },
          {
            title:'航运抵免税',
            align:"center",
            dataIndex: 'shippingCreditsTax'
          },
          {
            title:'礼品包装积分',
            align:"center",
            dataIndex: 'giftWrapCredits'
          },
          {
            title:'促销折扣',
            align:"center",
            dataIndex: 'promotionalRebates'
          },
          {
            title:'促销退税率',
            align:"center",
            dataIndex: 'promotionalRebatesTax'
          },
          {
            title:'市场预扣税',
            align:"center",
            dataIndex: 'marketplaceWithheldTax'
          },
          {
            title:'销售费用',
            align:"center",
            dataIndex: 'sellingFees'
          },
          {
            title:'fba费用',
            align:"center",
            dataIndex: 'fbaFees'
          },
          {
            title:'其他交易费用',
            align:"center",
            dataIndex: 'otherTransactionFees'
          },
          {
            title:'其他',
            align:"center",
            dataIndex: 'other'
          },
          {
            title:'总计',
            align:"center",
            dataIndex: 'total'
          },
          {
            title: '操作',
            dataIndex: 'action',
            align:"center",
            fixed:"right",
            width:147,
            scopedSlots: { customRender: 'action' }
          }
        ],
        url: {
          list: "/reportInfo/reportInfo/list",
          delete: "/reportInfo/reportInfo/delete",
          deleteBatch: "/reportInfo/reportInfo/deleteBatch",
          exportXlsUrl: "/reportInfo/reportInfo/exportXls",
          importExcelUrl: "reportInfo/reportInfo/importExcel",
          
        },
        dictOptions:{},
        superFieldList:[],
      }
    },
    created() {
    this.getSuperFieldList();
    },
    computed: {
      importExcelUrl: function(){
        return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`;
      },
    },
    methods: {
      initDictConfig(){
      },
      getSuperFieldList(){
        let fieldList=[];
        fieldList.push({type:'string',value:'settlementId',text:'结算id',dictCode:''})
        fieldList.push({type:'string',value:'type',text:'类型',dictCode:''})
        fieldList.push({type:'string',value:'orderId',text:'订单id',dictCode:''})
        fieldList.push({type:'string',value:'sku',text:'sku',dictCode:''})
        fieldList.push({type:'Text',value:'description',text:'描述',dictCode:''})
        fieldList.push({type:'int',value:'quantity',text:'数量',dictCode:''})
        fieldList.push({type:'string',value:'marketplace',text:'商铺',dictCode:''})
        fieldList.push({type:'string',value:'fulfilment',text:'实现',dictCode:''})
        fieldList.push({type:'string',value:'orderCity',text:'订单城市',dictCode:''})
        fieldList.push({type:'string',value:'orderState',text:'订单状态',dictCode:''})
        fieldList.push({type:'string',value:'orderPostal',text:'订单邮政',dictCode:''})
        fieldList.push({type:'string',value:'taxCollectionModel',text:'税收征收模式',dictCode:''})
        fieldList.push({type:'BigDecimal',value:'productSales',text:'产品价格',dictCode:''})
        fieldList.push({type:'BigDecimal',value:'productSalesTax',text:'产品销售税',dictCode:''})
        fieldList.push({type:'BigDecimal',value:'postageCredits',text:'邮资学分',dictCode:''})
        fieldList.push({type:'BigDecimal',value:'shippingCreditsTax',text:'航运抵免税',dictCode:''})
        fieldList.push({type:'BigDecimal',value:'giftWrapCredits',text:'礼品包装积分',dictCode:''})
        fieldList.push({type:'BigDecimal',value:'promotionalRebates',text:'促销折扣',dictCode:''})
        fieldList.push({type:'BigDecimal',value:'promotionalRebatesTax',text:'促销退税率',dictCode:''})
        fieldList.push({type:'BigDecimal',value:'marketplaceWithheldTax',text:'市场预扣税',dictCode:''})
        fieldList.push({type:'BigDecimal',value:'sellingFees',text:'销售费用',dictCode:''})
        fieldList.push({type:'BigDecimal',value:'fbaFees',text:'fba费用',dictCode:''})
        fieldList.push({type:'BigDecimal',value:'otherTransactionFees',text:'其他交易费用',dictCode:''})
        fieldList.push({type:'BigDecimal',value:'other',text:'其他',dictCode:''})
        fieldList.push({type:'BigDecimal',value:'total',text:'总计',dictCode:''})
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>