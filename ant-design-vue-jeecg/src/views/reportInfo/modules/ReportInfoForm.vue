<template>
  <a-spin :spinning="confirmLoading">
    <j-form-container :disabled="formDisabled">
      <a-form-model ref="form" :model="model" :rules="validatorRules" slot="detail">
        <a-row>
          <a-col :span="24">
            <a-form-model-item label="结算id" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="settlementId">
              <a-input v-model="model.settlementId" placeholder="请输入结算id"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="类型" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="type">
              <a-input v-model="model.type" placeholder="请输入类型"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="订单id" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="orderId">
              <a-input v-model="model.orderId" placeholder="请输入订单id"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="sku" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sku">
              <a-input v-model="model.sku" placeholder="请输入sku"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="描述" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="description">
              <a-input v-model="model.description" placeholder="请输入描述"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="数量" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="quantity">
              <a-input-number v-model="model.quantity" placeholder="请输入数量" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="商铺" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="marketplace">
              <a-input v-model="model.marketplace" placeholder="请输入商铺"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="实现" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="fulfilment">
              <a-input v-model="model.fulfilment" placeholder="请输入实现"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="订单城市" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="orderCity">
              <a-input v-model="model.orderCity" placeholder="请输入订单城市"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="订单状态" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="orderState">
              <a-input v-model="model.orderState" placeholder="请输入订单状态"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="订单邮政" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="orderPostal">
              <a-input v-model="model.orderPostal" placeholder="请输入订单邮政"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="税收征收模式" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="taxCollectionModel">
              <a-input v-model="model.taxCollectionModel" placeholder="请输入税收征收模式"  ></a-input>
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="产品价格" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="productSales">
              <a-input-number v-model="model.productSales" placeholder="请输入产品价格" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="产品销售税" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="productSalesTax">
              <a-input-number v-model="model.productSalesTax" placeholder="请输入产品销售税" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="邮资学分" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="postageCredits">
              <a-input-number v-model="model.postageCredits" placeholder="请输入邮资学分" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="航运抵免税" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="shippingCreditsTax">
              <a-input-number v-model="model.shippingCreditsTax" placeholder="请输入航运抵免税" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="礼品包装积分" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="giftWrapCredits">
              <a-input-number v-model="model.giftWrapCredits" placeholder="请输入礼品包装积分" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="促销折扣" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="promotionalRebates">
              <a-input-number v-model="model.promotionalRebates" placeholder="请输入促销折扣" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="促销退税率" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="promotionalRebatesTax">
              <a-input-number v-model="model.promotionalRebatesTax" placeholder="请输入促销退税率" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="市场预扣税" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="marketplaceWithheldTax">
              <a-input-number v-model="model.marketplaceWithheldTax" placeholder="请输入市场预扣税" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="销售费用" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="sellingFees">
              <a-input-number v-model="model.sellingFees" placeholder="请输入销售费用" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="fba费用" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="fbaFees">
              <a-input-number v-model="model.fbaFees" placeholder="请输入fba费用" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="其他交易费用" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="otherTransactionFees">
              <a-input-number v-model="model.otherTransactionFees" placeholder="请输入其他交易费用" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="其他" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="other">
              <a-input-number v-model="model.other" placeholder="请输入其他" style="width: 100%" />
            </a-form-model-item>
          </a-col>
          <a-col :span="24">
            <a-form-model-item label="总计" :labelCol="labelCol" :wrapperCol="wrapperCol" prop="total">
              <a-input-number v-model="model.total" placeholder="请输入总计" style="width: 100%" />
            </a-form-model-item>
          </a-col>
        </a-row>
      </a-form-model>
    </j-form-container>
  </a-spin>
</template>

<script>

  import { httpAction, getAction } from '@/api/manage'
  import { validateDuplicateValue } from '@/utils/util'

  export default {
    name: 'ReportInfoForm',
    components: {
    },
    props: {
      //表单禁用
      disabled: {
        type: Boolean,
        default: false,
        required: false
      }
    },
    data () {
      return {
        model:{
         },
        labelCol: {
          xs: { span: 24 },
          sm: { span: 5 },
        },
        wrapperCol: {
          xs: { span: 24 },
          sm: { span: 16 },
        },
        confirmLoading: false,
        validatorRules: {
        },
        url: {
          add: "/reportInfo/reportInfo/add",
          edit: "/reportInfo/reportInfo/edit",
          queryById: "/reportInfo/reportInfo/queryById"
        }
      }
    },
    computed: {
      formDisabled(){
        return this.disabled
      },
    },
    created () {
       //备份model原始值
      this.modelDefault = JSON.parse(JSON.stringify(this.model));
    },
    methods: {
      add () {
        this.edit(this.modelDefault);
      },
      edit (record) {
        this.model = Object.assign({}, record);
        this.visible = true;
      },
      submitForm () {
        const that = this;
        // 触发表单验证
        this.$refs.form.validate(valid => {
          if (valid) {
            that.confirmLoading = true;
            let httpurl = '';
            let method = '';
            if(!this.model.id){
              httpurl+=this.url.add;
              method = 'post';
            }else{
              httpurl+=this.url.edit;
               method = 'put';
            }
            httpAction(httpurl,this.model,method).then((res)=>{
              if(res.success){
                that.$message.success(res.message);
                that.$emit('ok');
              }else{
                that.$message.warning(res.message);
              }
            }).finally(() => {
              that.confirmLoading = false;
            })
          }
         
        })
      },
    }
  }
</script>