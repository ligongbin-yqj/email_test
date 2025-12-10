<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="4" :lg="5" :md="6" :sm="24">
            <a-form-item label="规则名称">
              <a-input placeholder="请输入规则名称" v-model="queryParam.ruleName"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="5" :md="6" :sm="24">
            <a-form-item label="产品类型">
              <j-dict-select-tag placeholder="请选择产品类型" v-model="queryParam.inventoryType" dictCode="productType"/>
            </a-form-item>
          </a-col>
            <a-col :xl="4" :lg="5" :md="6" :sm="24">
              <a-form-item label="创建人">
                <a-input placeholder="请输入创建人" v-model="queryParam.createBy"></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl="4" :lg="5" :md="6" :sm="24">
              <a-form-item label="状态">
                <j-dict-select-tag placeholder="请选择状态" v-model="queryParam.status" dictCode="rulestatus"/>
              </a-form-item>
            </a-col>
          <a-col :xl="4" :lg="5" :md="6" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
              <a-button @click="handleAdd" type="primary" icon="plus" style="margin-left: 8px">添加规则</a-button>
            </span>
          </a-col>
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
        <template #status="text, record">
          <a-tooltip :title="record.status === 'enable' ? '点击关闭' : '点击开启'">
            <a-switch
              :checked="record.status === 'enable'"
              checkedChildren="开启"
              unCheckedChildren="关闭"
              :loading="record.statusLoading"
              @change="(checked) => handleStatusChange(record, checked)"
              :class="record.status === 'enable' ? 'status-switch-active' : 'status-switch-inactive'"
            />
          </a-tooltip>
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
          <a @click="handleDetail(record)">详情</a>
          <a @click="handleEdit(record)" style="margin-left: 10px" >编辑</a>
          <a-popconfirm title="确定删除吗?" @confirm="() => handleDelete(record.id)" style="color: red;margin-left: 10px">
                  <a>删除</a>
                </a-popconfirm>
        </span>

      </a-table>
    </div>

    <erp-warning-rule-modal ref="modalForm" @ok="modalFormOk"></erp-warning-rule-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import ErpWarningRuleModal from './modules/ErpWarningRuleModal'
  import {filterMultiDictText} from '@/components/dict/JDictSelectUtil'

  export default {
    name: 'ErpWarningRuleList',
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      ErpWarningRuleModal
    },
    data () {
      return {
        description: 'erp_warning_rule管理页面',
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
            title:'规则名称',
            align:"center",
            dataIndex: 'ruleName'
          },
          {
            title:'产品类型',
            align:"center",
            dataIndex: 'inventoryType_dictText'
          },
          {
            title:'产品范围',
            align:"center",
            dataIndex: 'products'
          },
          {
            title:'监控指标',
            align:"center",
            dataIndex: 'metric'
          },
          {
            title:'创建时间',
            align:"center",
            dataIndex: 'createTime',
            customRender:function (text) {
              return !text?"":(text.length>10?text.substr(0,10):text)
            }
          },
          {
            title:'更新时间',
            align:"center",
            dataIndex: 'updateTime',
            customRender:function (text) {
              return !text?"":(text.length>10?text.substr(0,10):text)
            }
          },
          {
            title:'创建人',
            align:"center",
            dataIndex: 'createBy'
          },
          {
            title:'接收人',
            align:"center",
            dataIndex: 'recipientId'
          },
          {
            title:'状态',
            align:"center",
            dataIndex: 'enabled',
            customRender: (text, record,index) => {
              return <a-switch checked={text === 'ENABLED'} onChange={checked => this.handleStatusChange(checked, record, index)} />;
            }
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
          list: "/erpWarningRule/erpWarningRule/list",
          delete: "/erpWarningRule/erpWarningRule/delete",
          deleteBatch: "/erpWarningRule/erpWarningRule/deleteBatch",
          exportXlsUrl: "/erpWarningRule/erpWarningRule/exportXls",
          importExcelUrl: "erpWarningRule/erpWarningRule/importExcel",
          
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
        fieldList.push({type:'string',value:'ruleName',text:'规则名称',dictCode:''})
        fieldList.push({type:'string',value:'inventoryType',text:'产品类型',dictCode:'productType'})
        fieldList.push({type:'Text',value:'products',text:'产品范围',dictCode:''})
        fieldList.push({type:'string',value:'metric',text:'监控指标',dictCode:''})
        fieldList.push({type:'date',value:'createTime',text:'创建时间'})
        fieldList.push({type:'date',value:'updateTime',text:'更新时间'})
        fieldList.push({type:'string',value:'createBy',text:'创建人',dictCode:''})
        fieldList.push({type:'Text',value:'recipientId',text:'接收人',dictCode:''})
        fieldList.push({type:'string',value:'status',text:'状态',dictCode:'rulestatus'})
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>