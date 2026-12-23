package com.cxx.core;

import com.cxx.entity.Hist;
import org.assertj.core.util.Lists;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.IntStream;
/**
 * 核心算法
 * @author cxx
 * @version 1.0
 * &#064;date  2024/3/26
 */
public class CoreMath {
    /**
     * 计算相关系数并排序
     * @return Map<Integer,Double>
     */
    public static Map<Integer,Double> computeNeighbor(Integer key, Map<Integer, List<Hist>> map, int type) {
        Map<Integer,Double> distMap = new TreeMap<>();
        List<Hist> userItems=map.get(key);
        map.forEach((k,v)->{
            //排除此用户
            if(!k.equals(key)){
                //关系系数
                double coefficient = relateDist(v,userItems,type);
                //关系距离
                distMap.put(k,coefficient);
            }
        });
        return distMap;
    }
    /**
     * 计算两个序列间的相关系数
     * @param type 类型0基于用户推荐
     * @return double
     */
    private static double relateDist(List<Hist> xList, List<Hist> yList,int type) {
        List<Double> xs= Lists.newArrayList();
        List<Double> ys= Lists.newArrayList();
        xList.forEach(x->{
            yList.forEach(y->{
                if(type==0){
                    if(Objects.equals(x.getBlogId(), y.getBlogId())){
                        xs.add(x.getScore());
                        ys.add(y.getScore());
                    }
                }else{
                    if(Objects.equals(x.getBlogId(), y.getBlogId())){
                        xs.add(x.getScore());
                        ys.add(y.getScore());
                    }
                }
            });
        });
        return getRelate(xs,ys);
    }

    /**
     * 方法描述: 皮尔森（pearson）相关系数计算
     * @param xs x集合
     * @param ys y集合
     * &#064;Return  {@link double}
     * @author cxx
     * &#064;date  2024年3月26日 11:03:20
     */
    public static double getRelate(List<Double> xs, List<Double> ys){
        int n=xs.size();
        //至少有两个元素
        if (n<2) {
            return 0D;
        }
        double Ex= xs.stream().mapToDouble(x->x).sum();
        double Ey=ys.stream().mapToDouble(y->y).sum();
        double Ex2=xs.stream().mapToDouble(x->Math.pow(x,2)).sum();
        double Ey2=ys.stream().mapToDouble(y->Math.pow(y,2)).sum();
        double Exy= IntStream.range(0,n).mapToDouble(i->xs.get(i)*ys.get(i)).sum();
        double numerator=Exy-Ex*Ey/n;
        double denominator=Math.sqrt((Ex2-Math.pow(Ex,2)/n)*(Ey2-Math.pow(Ey,2)/n));
        if (denominator==0) {
            return 0D;
        }
        return numerator/denominator;
    }
}
