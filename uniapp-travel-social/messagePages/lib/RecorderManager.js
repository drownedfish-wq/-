// #ifdef H5
import Recorder from '../../lib/recorder.mp3.min.js';
// #endif

export default class RecorderManager {
    recorder = null;
    uniStartTime = null;
    recording = false;
    onRecordingComplete = null;

    constructor() {
        // #ifdef H5
        this.recorder = Recorder({
            type: 'mp3',
            sampleRate: 16000,
            bitRate: 16,
            onProcess: function () {}
        });
        // #endif

        // #ifndef H5
        this.recorder = uni.getRecorderManager();
        // #endif
    }

    onRecordComplete(callBack) {
        this.onRecordingComplete = callBack;
        // #ifndef H5
        this.initUniRecorder();
        // #endif
    }

    initUniRecorder() {
        this.recorder.onStop((res) => {
            const duration = Date.now() - this.uniStartTime;
            res.duration = duration;
            this.onRecordingComplete(res, duration);
        });

        this.recorder.onError((e) => {
            this.recording = false;
            this.recorder.stop();
            console.log('录音失败', e);
        });
    }

    authorize() {
        return new Promise((resolve, reject) => {
            // #ifdef H5
            this.recorder.open(() => {
                resolve();
            }, (e) => {
                this.recorder.close();
                reject(e);
            });
            // #endif

            // #ifndef H5
            if (uni.authorize) {
                uni.authorize({
                    scope: 'scope.record',
                    success() {
                        resolve();
                    },
                    fail: (e) => {
                        reject(e);
                    }
                });
            }
            // #endif
        });
    }

    start() {
        this.recording = true;

        // #ifdef H5
        this.recorder.start();
        // #endif

        // #ifndef H5
        try {
            this.recorder.start({
                duration: 600000
            });
            this.uniStartTime = Date.now();
        } catch (e) {
            console.log(e);
        }
        // #endif
    }

    stop() {
        this.recording = false;

        // #ifdef H5
        this.recorder.stop((blob, duration) => {
            const file = new File([blob], 'audio.mp3', { type: blob.type });
            file.tempFilePath = URL.createObjectURL(blob);
            file.duration = duration;
            this.onRecordingComplete(file, duration);
        }, (msg) => {
            console.log('录音失败', msg);
        });
        // #endif

        // #ifndef H5
        try {
            this.recorder.stop();
        } catch (e) {
            console.log(e);
        }
        // #endif
    }
}
