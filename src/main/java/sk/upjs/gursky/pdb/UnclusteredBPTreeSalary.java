package sk.upjs.gursky.pdb;

import sk.upjs.gursky.bplustree.BPTree;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UnclusteredBPTreeSalary extends BPTree<SalaryKey, SalaryOffsetEntry> {
    public static final int PAGE_SIZE = 4096;

    public UnclusteredBPTreeSalary(File indexFile) {
        super(SalaryOffsetEntry.class, indexFile);
    }

    public static UnclusteredBPTreeSalary newTreeBulkLoading(File indexFile) throws IOException, ClassNotFoundException {

        File dataFile = new File("person.tab");
        RandomAccessFile raf = new RandomAccessFile(dataFile, "r");
        FileChannel channel = raf.getChannel();
        ByteBuffer buffer = ByteBuffer.allocateDirect(PAGE_SIZE);

        List<SalaryOffsetEntry> values = new ArrayList<>();

        for (int offset = 0; offset < raf.length(); offset += PAGE_SIZE) {
            buffer.clear(); // previniem pasku a zmazem ju
            channel.position(offset); // presuniem sa na disku na zaciatok stranky
            channel.read(buffer); // nacitam stranku do buffra
            buffer.rewind(); // previniem pasku/buffer na zaciatok
            int personCount = buffer.getInt();
            for (int i = 0; i < personCount; i++) {
                PersonEntry entry = new PersonEntry();
                entry.load(buffer);
                long entryOffset = offset + 4L + i * entry.getSize();
                values.add(new SalaryOffsetEntry(entry.salary,  entryOffset));
            }
        }
        raf.close();
        channel.close();

        Collections.sort(values);

        var tree = new UnclusteredBPTreeSalary(indexFile);
        tree.openAndBatchUpdate(values.iterator(), values.size());
        return tree;
    }

    List<PersonEntry> unclusteredIntervalQuery(SalaryKey lower, SalaryKey upper) {

        List<SalaryOffsetEntry> salaryEntries = this.intervalQuery(lower, upper);

        List<PersonEntry> result = new ArrayList<>();
        File dataFile = new File("person.tab");

        try(RandomAccessFile raf = new RandomAccessFile(dataFile, "r")) {
            FileChannel channel = raf.getChannel();
            ByteBuffer buffer = ByteBuffer.allocateDirect(PAGE_SIZE);

            for (SalaryOffsetEntry entry : salaryEntries) {
                int localOffset = (int) (entry.offset % PAGE_SIZE);
                long pageOffset = entry.offset - localOffset;

                buffer.clear();
                channel.position(pageOffset);
                channel.read(buffer); // nacitam stranku do buffra
                buffer.position(localOffset); // previniem pasku/buffer na zaciatok záznamu

                PersonEntry personEntry = new PersonEntry();
                personEntry.load(buffer);
                result.add(personEntry);
            }
            return result;
        } catch (IOException ex) {
            ex.printStackTrace();
        }
        return null;
    }



}