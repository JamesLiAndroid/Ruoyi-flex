import autoImport from 'unplugin-auto-import/vite'
//import { ElementPlusResolver } from 'unplugin-vue-components/resolvers';

export default function createAutoImport() {
    return autoImport({
        //resolvers: [ElementPlusResolver()],
        imports: [
            'vue',
            'vue-router',
            // {
            //     'vuex': ['useStore']
            // }
          'pinia'
        ],
        dts: false
    })
}
