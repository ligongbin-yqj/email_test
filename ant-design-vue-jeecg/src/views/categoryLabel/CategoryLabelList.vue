<template>
  <a-card :bordered="false">
    <!-- 查询区域 -->
    <div class="table-page-search-wrapper">
      <a-form layout="inline" @keyup.enter.native="searchQuery">
        <a-row :gutter="24">
          <a-col :xl="4" :lg="5" :md="6" :sm="24">
            <a-form-item label="标签">
              <a-input placeholder="请输入标签" v-model="queryParam.lablel"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="5" :md="6" :sm="24">
            <a-form-item label="品牌">
              <a-input placeholder="请输入品牌" v-model="queryParam.brand"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="5" :md="6" :sm="24">
            <a-form-item label="类目">
              <a-input placeholder="请输入类目" v-model="queryParam.category"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="5" :md="6" :sm="24">
            <a-form-item label="强制更新标签状态">
              <a-input placeholder="请输入强制更新标签状态" v-model="queryParam.status"></a-input>
            </a-form-item>
          </a-col>
          <a-col :xl="4" :lg="5" :md="6" :sm="24">
            <span style="float: left;overflow: hidden;" class="table-page-search-submitButtons">
              <a-button type="primary" @click="searchQuery" icon="search">查询</a-button>
              <a-button type="primary" @click="searchReset" icon="reload" style="margin-left: 8px">重置</a-button>
            </span>
          </a-col>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class="table-operator">
      <a-button type="primary" icon="download" @click="handleExportXls('标签类目表')">导出</a-button>
      <a-upload name="file" :showUploadList="false" :multiple="false" :headers="tokenHeader" :action="importExcelUrl" @change="handleImportExcel">
        <a-button type="primary" icon="import">导入</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <a-dropdown v-if="selectedRowKeys.length > 0">
        <a-menu slot="overlay">
          <a-menu-item key="1" @click="batchDel"><a-icon type="delete"/>删除</a-menu-item>
        </a-menu>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>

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
          <a @click="handleDetail(record)">详情</a>
        </span>

      </a-table>
    </div>

    <category-label-modal ref="modalForm" @ok="modalFormOk"></category-label-modal>
  </a-card>
</template>

<script>

  import '@/assets/less/TableExpand.less'
  import { mixinDevice } from '@/utils/mixin'
  import { JeecgListMixin } from '@/mixins/JeecgListMixin'
  import CategoryLabelModal from './modules/CategoryLabelModal'
  import {filterMultiDictText} from '@/components/dict/JDictSelectUtil'

  export default {
    name: 'CategoryLabelList',
    mixins:[JeecgListMixin, mixinDevice],
    components: {
      CategoryLabelModal
    },
    data () {
      return {
        description: '标签类目表管理页面',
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
            title:'排序',
            align:"center",
            dataIndex: 'sortNum'
          },
          {
            title:'标签',
            align:"center",
            dataIndex: 'lablel'
          },
          {
            title:'品牌',
            align:"center",
            dataIndex: 'brand'
          },
          {
            title:'适合产品',
            align:"center",
            dataIndex: 'suitableProduct'
          },
          {
            title:'受众',
            align:"center",
            dataIndex: 'audienceGroup'
          },
          {
            title:'类目',
            align:"center",
            dataIndex: 'category'
          },
          {
            title:'标签类型',
            align:"center",
            dataIndex: 'labelType'
          },
          {
            title:'视频链接',
            align:"center",
            dataIndex: 'videoLink'
          },
          {
            title:'强制更新标签状态',
            align:"center",
            dataIndex: 'status'
          },
          {
            title:'场景',
            align:"center",
            dataIndex: 'scene'
          },
          {
            title:'达人类型',
            align:"center",
            dataIndex: 'expertTypes'
          },
          {
            title:'其他',
            align:"center",
            dataIndex: 'others'
          },
          {
            title:'同步时间',
            align:"center",
            dataIndex: 'asycTime',
            customRender:function (text) {
              return !text?"":(text.length>10?text.substr(0,10):text)
            }
          },
          {
            title:'同步状态',
            align:"center",
            dataIndex: 'asycStatus'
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
          list: "/categoryLabelNew/categoryLabel/list",
          delete: "/categoryLabelNew/categoryLabel/delete",
          deleteBatch: "/categoryLabelNew/categoryLabel/deleteBatch",
          exportXlsUrl: "/categoryLabelNew/categoryLabel/exportXls",
          importExcelUrl: "categoryLabelNew/categoryLabel/importExcel",
          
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
        fieldList.push({type:'int',value:'sortNum',text:'排序',dictCode:''})
        fieldList.push({type:'string',value:'lablel',text:'标签',dictCode:''})
        fieldList.push({type:'string',value:'brand',text:'品牌',dictCode:''})
        fieldList.push({type:'string',value:'suitableProduct',text:'适合产品',dictCode:''})
        fieldList.push({type:'string',value:'audienceGroup',text:'受众',dictCode:''})
        fieldList.push({type:'string',value:'category',text:'类目',dictCode:''})
        fieldList.push({type:'string',value:'labelType',text:'标签类型',dictCode:''})
        fieldList.push({type:'string',value:'videoLink',text:'视频链接',dictCode:''})
        fieldList.push({type:'string',value:'status',text:'强制更新标签状态',dictCode:''})
        fieldList.push({type:'string',value:'scene',text:'场景',dictCode:''})
        fieldList.push({type:'string',value:'expertTypes',text:'达人类型',dictCode:''})
        fieldList.push({type:'string',value:'others',text:'其他',dictCode:''})
        fieldList.push({type:'date',value:'asycTime',text:'同步时间'})
        fieldList.push({type:'string',value:'asycStatus',text:'同步状态',dictCode:'asyc_status'})
        this.superFieldList = fieldList
      }
    }
  }
</script>
<style scoped>
  @import '~@assets/less/common.less';
</style>