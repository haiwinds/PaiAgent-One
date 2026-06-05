import React, { useRef, useState, useEffect } from 'react';
import { Button, Slider, Typography } from 'antd';
import {
  PlayCircleFilled,
  PauseCircleFilled,
  SoundOutlined,
} from '@ant-design/icons';

const { Text } = Typography;

interface Props {
  audioBase64?: string;
  audioUrl?: string;
  format?: string;
}

const AudioPlayer: React.FC<Props> = ({ audioBase64, audioUrl, format = 'wav' }) => {
  const audioRef = useRef<HTMLAudioElement | null>(null);
  const [playing, setPlaying] = useState(false);
  const [currentTime, setCurrentTime] = useState(0);
  const [duration, setDuration] = useState(0);

  // Build audio source
  const src = audioUrl || (audioBase64 ? `data:audio/${format};base64,${audioBase64}` : '');

  useEffect(() => {
    if (src) {
      const audio = new Audio(src);
      audioRef.current = audio;

      audio.addEventListener('loadedmetadata', () => {
        setDuration(audio.duration);
      });
      audio.addEventListener('timeupdate', () => {
        setCurrentTime(audio.currentTime);
      });
      audio.addEventListener('ended', () => {
        setPlaying(false);
        setCurrentTime(0);
      });

      return () => {
        audio.pause();
        audio.src = '';
      };
    }
  }, [src]);

  const togglePlay = () => {
    if (!audioRef.current) return;
    if (playing) {
      audioRef.current.pause();
    } else {
      audioRef.current.play();
    }
    setPlaying(!playing);
  };

  const onSliderChange = (value: number) => {
    if (audioRef.current) {
      audioRef.current.currentTime = value;
      setCurrentTime(value);
    }
  };

  const formatTime = (seconds: number) => {
    const m = Math.floor(seconds / 60);
    const s = Math.floor(seconds % 60);
    return `${m}:${s.toString().padStart(2, '0')}`;
  };

  if (!src) return null;

  return (
    <div
      style={{
        padding: '12px 16px',
        background: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
        borderRadius: 10,
        color: '#fff',
      }}
    >
      <div
        style={{
          display: 'flex',
          alignItems: 'center',
          gap: 8,
          marginBottom: 8,
        }}
      >
        <SoundOutlined style={{ fontSize: 16 }} />
        <Text style={{ color: '#fff', fontWeight: 600, fontSize: 13 }}>
          AI Podcast Audio
        </Text>
      </div>

      <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
        <Button
          type="text"
          size="large"
          icon={
            playing ? (
              <PauseCircleFilled style={{ color: '#fff', fontSize: 28 }} />
            ) : (
              <PlayCircleFilled style={{ color: '#fff', fontSize: 28 }} />
            )
          }
          onClick={togglePlay}
          style={{ padding: 0, width: 36, height: 36 }}
        />
        <div style={{ flex: 1 }}>
          <Slider
            min={0}
            max={duration || 100}
            step={0.1}
            value={currentTime}
            onChange={onSliderChange}
            tooltip={{ formatter: (v) => formatTime(v || 0) }}
            styles={{
              track: { background: '#fff' },
              rail: { background: 'rgba(255,255,255,0.3)' },
            }}
          />
        </div>
        <Text style={{ color: 'rgba(255,255,255,0.8)', fontSize: 11, whiteSpace: 'nowrap' }}>
          {formatTime(currentTime)} / {formatTime(duration)}
        </Text>
      </div>
    </div>
  );
};

export default AudioPlayer;
