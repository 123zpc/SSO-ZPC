"use client";

import { Float } from "@react-three/drei";
import { Canvas, useFrame } from "@react-three/fiber";
import { useRef } from "react";
import * as THREE from "three";

function Sculpture() {
  const shellRef = useRef<THREE.Mesh>(null);
  const ringRef = useRef<THREE.Mesh>(null);

  useFrame((state) => {
    const elapsed = state.clock.getElapsedTime();
    if (shellRef.current) {
      shellRef.current.rotation.x = elapsed * 0.18;
      shellRef.current.rotation.y = elapsed * 0.26;
    }
    if (ringRef.current) {
      ringRef.current.rotation.z = elapsed * 0.2;
      ringRef.current.rotation.x = Math.sin(elapsed * 0.45) * 0.35;
    }
  });

  return (
    <group>
      <Float speed={1.8} rotationIntensity={0.35} floatIntensity={0.8}>
        <mesh ref={shellRef}>
          <icosahedronGeometry args={[1.35, 12]} />
          <meshStandardMaterial
            color="#f7ecdd"
            metalness={0.1}
            roughness={0.18}
            emissive="#bf6f45"
            emissiveIntensity={0.06}
          />
        </mesh>
      </Float>
      <mesh ref={ringRef} rotation={[1.1, 0, 0]}>
        <torusGeometry args={[2.15, 0.03, 32, 180]} />
        <meshStandardMaterial color="#15352f" roughness={0.2} metalness={0.7} />
      </mesh>
      <mesh position={[0, 0, -1.3]}>
        <sphereGeometry args={[0.8, 48, 48]} />
        <meshStandardMaterial color="#bf6f45" transparent opacity={0.24} />
      </mesh>
    </group>
  );
}

export function HeroCanvas() {
  return (
    <div className="pointer-events-none absolute inset-0">
      <Canvas camera={{ position: [0, 0, 6.4], fov: 42 }}>
        <color attach="background" args={["#f4ecdf"]} />
        <ambientLight intensity={1.15} />
        <directionalLight position={[4, 5, 4]} intensity={1.65} />
        <directionalLight position={[-4, -3, 3]} intensity={0.75} color="#bf6f45" />
        <Sculpture />
      </Canvas>
    </div>
  );
}
