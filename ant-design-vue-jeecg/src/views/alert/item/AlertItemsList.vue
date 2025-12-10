<template>
  <a-card :bordered='false'>
    <!-- 查询区域 -->
    <div class='table-page-search-wrapper'>
      <a-form layout='inline' @keyup.enter.native='searchQuery'>
        <a-row :gutter='24'>
          <a-col :xl='4' :lg='5' :md='6' :sm='24'>
            <a-form-item label='事项名称'>
              <j-input placeholder='请输入事项名称' v-model='queryParam.name'></j-input>
            </a-form-item>
          </a-col>
          <a-col :xl='10' :lg='11' :md='12' :sm='24'>
            <a-form-item label='预警时间'>
              <a-range-picker v-model:value="queryParam.nextAlertTimeRange" show-time :placeholder="['开始时间', '结束时间']" @change="onNextAlertTimeChange"/>
<!--              <j-date placeholder='请选择开始时间' class='query-group-cust' v-model='queryParam.nextAlertTime_begin':show-time="true" date-format="YYYY-MM-DD HH:mm:ss"></j-date>-->
<!--              <span class='query-group-split-cust'></span>-->
<!--              <j-date placeholder='请选择结束时间' class='query-group-cust' v-model='queryParam.nextAlertTime_end' :show-time="true" date-format="YYYY-MM-DD HH:mm:ss"></j-date>-->
            </a-form-item>
          </a-col>
          <a-col :xl='4' :lg='5' :md='6' :sm='24'>
            <a-form-item label='状态'>
              <JSearchSelectTag
                placeholder="请选择状态"
                v-model:value="queryParam.status"
                :dictOptions="dictOptions['alert_item_status']">
              </JSearchSelectTag>
              {{ selectValue }}
            </a-form-item>
          </a-col>
          <a-col :xl='4' :lg='5' :md='6' :sm='24'>
            <a-form-item label='启用状态'>
              <JSearchSelectTag
                placeholder="请选择启用状态"
                v-model:value="queryParam.enabled"
                :dictOptions="[{'text':'启用','value':'ENABLED'},{'text':'禁用','value':'DISABLED'}]">
              </JSearchSelectTag>
              {{ selectValue }}
            </a-form-item>
          </a-col>
          <template v-if='toggleSearchStatus'>
<!--            <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item label='预警周期'>
                <j-dict-select-tag placeholder='请选择周期类型' v-model='queryParam.cycleType'
                                   dictCode='alert_cycle_type' />
              </a-form-item>
            </a-col>
            <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item label='提醒次数'>
                <a-input placeholder='请输入提醒次数' v-model='queryParam.alertCount'></a-input>
              </a-form-item>
            </a-col>
            <a-col :xl='6' :lg='7' :md='8' :sm='24'>
              <a-form-item label='提醒间隔时间（小时）'>
                <a-input placeholder='请输入提醒间隔时间（小时）' v-model='queryParam.alertIntervalHours'></a-input>
              </a-form-item>
            </a-col>-->
          </template>
        </a-row>
      </a-form>
    </div>
    <!-- 查询区域-END -->

    <!-- 操作按钮区域 -->
    <div class='table-operator'>
      <a-button @click='handleAdd' type='primary' icon='plus'>新增</a-button>
<!--      <a-button type='primary' icon='download' @click="handleExportXls('预警事项表')">导出</a-button>-->
      <a-upload name='file' :showUploadList='false' :multiple='false' :headers='tokenHeader' :action='importExcelUrl'
                @change='handleImportExcel'>
        <a-button type='primary' icon='import'>导入</a-button>
      </a-upload>
      <!-- 高级查询区域 -->
      <a-button type='primary' @click='searchQuery' icon='search' style='margin-left: 8px'>查询</a-button>
      <a-button type='primary' @click='searchReset' icon='reload' style='margin-left: 8px'>重置</a-button>
      <j-super-query :fieldList='superFieldList' ref='superQueryModal'
                     @handleSuperQuery='handleSuperQuery'></j-super-query>
      <a-dropdown v-if='selectedRowKeys.length > 0'>
        <a-menu slot='overlay'>
          <a-menu-item key='1' @click='batchDel'>
            <a-icon type='delete' />
            删除
          </a-menu-item>
          <a-menu-item key='2' @click='batchOperate("启用")'>
            <a-icon type='' />
            启用
          </a-menu-item>
          <a-menu-item key='3' @click='batchOperate("完成")'>
            <a-icon type='' />
            完成
          </a-menu-item>
        </a-menu>
        <a-button style='margin-left: 8px'> 批量操作
          <a-icon type='down' />
        </a-button>
      </a-dropdown>
    </div>

    <!-- table区域-begin -->
    <div>
      <div class='ant-alert ant-alert-info' style='margin-bottom: 16px;'>
        <i class='anticon anticon-info-circle ant-alert-icon'></i> 已选择 <a
        style='font-weight: 600'>{{ selectedRowKeys.length }}</a>项
        <a style='margin-left: 24px' @click='onClearSelected'>清空</a>
      </div>

      <a-table
        ref='table'
        size='middle'
        :scroll='{x:true}'
        bordered
        rowKey='id'
        :columns='columns'
        :dataSource='dataSource'
        :pagination='ipagination'
        :loading='loading'
        :rowSelection='{selectedRowKeys: selectedRowKeys, onChange: onSelectChange}'
        class='j-table-force-nowrap'
        @change='handleTableChange'>
        <span slot="actions" slot-scope="text, record">
          <a-tag v-for="(value, index) in text" :key="index">{{filterMultiDictText(recipientIds, value)}}</a-tag>
        </span>
        <template slot='htmlSlot' slot-scope='text'>
          <div v-html='text'></div>
        </template>
        <template slot='imgSlot' slot-scope='text'>
          <span v-if='!text' style='font-size: 12px;font-style: italic;'>无图片</span>
          <img v-else :src='getImgView(text)' height='25px' alt=''
               style='max-width:80px;font-size: 12px;font-style: italic;' />
        </template>
        <template slot='fileSlot' slot-scope='text'>
          <span v-if='!text' style='font-size: 12px;font-style: italic;'>无文件</span>
          <a-button
            v-else
            :ghost='true'
            type='primary'
            icon='download'
            size='small'
            @click='downloadFile(text)'>
            下载
          </a-button>
        </template>

        <span slot='action' slot-scope='text, record'>
          <a @click='gotoEdit(record)'>编辑</a>

          <a-divider type='vertical' />
          <a-dropdown>
            <a class='ant-dropdown-link'>更多 <a-icon type='down' /></a>
            <a-menu slot='overlay'>
              <a-menu-item>
                <a @click='handleDetail(record)'>详情</a>
              </a-menu-item>
              <a-menu-item>
                <a-popconfirm title='确定删除吗?' @confirm='() => handleDelete(record.id)'>
                  <a>删除</a>
                </a-popconfirm>
              </a-menu-item>
            </a-menu>
          </a-dropdown>
        </span>

      </a-table>
    </div>

    <alert-items-modal ref='modalForm' @ok='modalFormOk'></alert-items-modal>
  </a-card>
</template>

<script>

import { httpAction, getAction } from '@api/manage'
import JInput from '@/components/jeecg/JInput'
import '@assets/less/TableExpand.less'
import { mixinDevice } from '@/utils/mixin'
import { JeecgListMixin } from '@/mixins/JeecgListMixin'
import AlertItemsModal from './modules/AlertItemsModal.vue'
import { filterMultiDictText } from '@comp/dict/JDictSelectUtil'

export default {
  name: 'AlertItemsList',
  mixins: [JeecgListMixin, mixinDevice],
  components: {
    AlertItemsModal,
    JInput
  },
  data() {
    return {
      description: '预警事项表管理页面',
      // 表头
      columns: [
        {
          title: '#',
          dataIndex: '',
          key: 'rowIndex',
          width: 60,
          align: 'center',
          customRender: function(t, r, index) {
            return parseInt(index) + 1
          }
        },
        {
          title: '事项名称',
          align: 'center',
          dataIndex: 'name'
        },
        {
          title: '预警时间',
          align: 'center',
          sorter: true,
          dataIndex: 'nextAlertTime'
        },
        {
          title: '预警周期',
          align: 'center',
          dataIndex: 'cycleType_dictText',
          customRender: (text,record,index) => (
            text ? text === '自定义天数' ? "每" + record.cycleDays + "天":  text : ''
          )
        },
        {
          title: '提醒次数',
          align: 'center',
          dataIndex: 'alertCount',
          customRender: (text, record, index) => ((record.alertCount - record.remainingAlertCount) + '/' + record.alertCount)
        },
        {
          title: '提醒间隔时间（小时）',
          align: 'center',
          dataIndex: 'alertIntervalHours'
        },
        {
          title: '提前提醒天数',
          align: 'center',
          dataIndex: 'advanceDays'
        },
        {
          title: '启用状态',
          align: 'center',
          dataIndex: 'enabled',
          customRender: (text, record, index) => {
            return <a-switch checked={text === 'ENABLED'} disabled={record.status === 'COMPLETED' || record.status === 'TRIGGERED'} onChange={checked => this.handleStatusChange(checked, record, index)} />
          }
        },
        {
          title: '状态',
          align: 'center',
          dataIndex: 'status_dictText',
        },
        {
          title: '接收人',
          align: 'center',
          dataIndex: 'recipientsAndType',
          scopedSlots: { customRender: 'actions' },
        },
        {
          title: '创建人',
          align: 'center',
          dataIndex: 'createBy'
        },
        {
          title: '创建时间',
          align: 'center',
          sorter: true,
          dataIndex: 'createTime',
          customRender: function(text) {
            return !text ? '' : (text.length > 10 ? text.substr(0, 10) : text)
          }
        },
        {
          title: '操作',
          dataIndex: 'action',
          align: 'center',
          fixed: 'right',
          width: 147,
          scopedSlots: { customRender: 'action' }
        }
      ],
      url: {
        list: '/alert/alertItems/list',
        delete: '/alert/alertItems/delete',
        deleteBatch: '/alert/alertItems/deleteBatch',
        editBatch:'/alert/alertItems/editBatch',
        exportXlsUrl: '/alert/alertItems/exportXls',
        importExcelUrl: 'alert/alertItems/importExcel',
      },
      dictOptions: {},
      superFieldList: [],
      recipientIds:[],
    }
  },
  created() {
    this.loadDictOptions('alert_item_status')
    this.loadDictOptions('alert_cycle_type')
    this.getSuperFieldList();
    this.getRecipientIds();
  },
  computed: {
    importExcelUrl: function() {
      return `${window._CONFIG['domianURL']}/${this.url.importExcelUrl}`
    }
  },
  methods: {
    filterMultiDictText,
    getRecipientIds(){
      getAction(`/wechat/wechatConfig/getWechatList`,{}).then(res=>{
        if (res.success && res.result && res.result.length > 0) {
          let tempArr = [];
          for(let i = 0;i < res.result.length ; i++){
            let item = res.result[i];
            let type = item.type === "wechat" ? "微信" : "企微";
            let recipientId = item.type === "wechat" ? item.openId : item.groupId;
            tempArr.push({value:recipientId + "--" + item.type,text:item.username + "--" +type})
          }
          this.recipientIds = tempArr;
          console.log(JSON.stringify(this.recipientIds))
        }
      })
    },
    onNextAlertTimeChange(value, dateString){
      this.queryParam.nextAlertTime_begin=dateString[0];
      this.queryParam.nextAlertTime_end=dateString[1];
    },

    gotoEdit(record){
      if(record.status === 'COMPLETED'){
        this.$message.warning('已完成事项不可修改！')
        return;
      }
      this.handleEdit(record);
    },
    batchOperate(operateType) {
      if (this.selectedRowKeys.length <= 0) {
        this.$message.warning('请选择一条记录！')
      } else {
        let objArr = [];
        for (var a = 0; a < this.selectedRowKeys.length; a++) {
          let obj = {};
          if(operateType === '启用'){
            obj.enabled = "ENABLED"
          }else if(operateType === '完成'){
            obj.status = "COMPLETED"
          }
          obj.id =  this.selectedRowKeys[a]
          objArr.push(obj);
        }
        var that = this
        this.$confirm({
          title: '确认' + operateType,
          content: '是否'+operateType+'选中数据?',
          onOk: function() {
            that.loading = true
            httpAction(that.url.editBatch, objArr,"post").then((res) => {
              if (res.success) {
                that.loadData()
              } else {
                that.$message.warning(res.message)
              }
            }).finally(() => {
              that.loading = false
            })
          }
        })
      }
    },
    // 启用状态切换
    handleStatusChange(checked, record, index) {
      // checked为true时表示切换为启用
      record.enabled = checked ? 'ENABLED' : 'DISABLED'
      try {
        httpAction(this.url.editBatch, [record], 'post').then((res) => {
          // 失败需要返回原始状态
          if (!res.success) {
            record.enabled = !checked ? 'ENABLED' : 'DISABLED'
          }else{
            this.loadData(1);
          }
        })
      } catch (error) {
        // 失败需要返回原始状态
        record.enabled = !checked ? 'ENABLED' : 'DISABLED'
        console.log('失败！！！')
      }
    },
    //字典code查询字典项
    loadDictOptions(dictCode) {
      getAction(`/sys/dict/getDictItems/${dictCode}`, {}).then(res => {
        if (res.success) {
          let tempArr = res.result.map(item => ({ value: item.value, text: item.text }))
          console.log(dictCode + '字典项：' + JSON.stringify(tempArr))
          this.$set(this.dictOptions, dictCode, tempArr)
        } else {
          console.error('getDictItems error: : ', res)
          this.$set(this.dictOptions, dictCode, [])
        }
      })
    },
    getSuperFieldList() {
      let fieldList = []
      fieldList.push({ type: 'string', value: 'name', text: '事项名称', dictCode: '' })
      fieldList.push({ type: 'datetime', value: 'alertTime', text: '初始预警时间' })
      fieldList.push({ type: 'date', value: 'nextAlertTime', text: '预警时间' })
      fieldList.push({ type: 'string', value: 'cycleType', text: '周期类型', dictCode: 'alert_cycle_type' })
      fieldList.push({ type: 'int', value: 'cycleDays', text: '自定义周期天数', dictCode: '' })
      fieldList.push({ type: 'int', value: 'alertCount', text: '提醒次数', dictCode: '' })
      fieldList.push({ type: 'int', value: 'alertIntervalHours', text: '提醒间隔时间（小时）', dictCode: '' })
      fieldList.push({ type: 'int', value: 'advanceDays', text: '提前提醒天数', dictCode: '' })
      fieldList.push({
        type: 'list_multi',
        value: 'recipientIds',
        text: '接收人',
        dictTable: '',
        dictText: '',
        dictCode: ''
      })
      fieldList.push({ type: 'Text', value: 'remark', text: '备注', dictCode: '' })
      fieldList.push({ type: 'string', value: 'status', text: '状态', dictCode: 'alert_item_status' })
      fieldList.push({ type: 'switch', value: 'enabled', text: '启用状态' })
      fieldList.push({ type: 'string', value: 'createBy', text: '创建人', dictCode: '' })
      fieldList.push({ type: 'date', value: 'createTime', text: '创建时间' })
      this.superFieldList = fieldList
    }
  }
}
</script>
<style scoped>
@import '~@assets/less/common.less';
</style>