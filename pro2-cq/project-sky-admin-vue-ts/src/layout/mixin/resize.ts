import { Component, Vue } from 'vue-property-decorator'
import { AppModule, DeviceType } from '@/store/modules/app'

@Component({
    'name': 'ResizeMixin'
})
export default class extends Vue {
    get device () {
      return AppModule.device
    }

    get sidebar () {
      return AppModule.sidebar
    }

  beforeMount() {
    window.addEventListener('resize', this.resizeHandler)
  }

  mounted() {
    AppModule.ToggleDevice(DeviceType.Desktop)
  }

  beforeDestroy() {
    window.removeEventListener('resize', this.resizeHandler)
  }

  private resizeHandler() {
    if (!document.hidden && this.device !== DeviceType.Desktop) {
      AppModule.ToggleDevice(DeviceType.Desktop)
    }
  }
}
